package com.example.wishlist.service;

import com.example.wishlist.bot.WishlistMessageFormatter;
import com.example.wishlist.entity.User;
import com.example.wishlist.entity.WishlistItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramUpdateService {

    private static final Pattern VALID_HTTPS_URL = Pattern.compile("^https://\\S+$");

    private final UserService userService;
    private final WishlistItemService wishlistItemService;
    private final WishlistMessageFormatter messageFormatter;
    private final TelegramClient telegramClient;

    @FunctionalInterface
    private interface CommandHandler {
        void handle(Long chatId, String username);
    }

    private final Map<String, CommandHandler> commandHandlers = Map.of(
            "/start", (chatId, username) -> handleStart(chatId, username),
            "/help", (chatId, username) -> handleHelp(chatId),
            "/list", (chatId, username) -> handleList(chatId)
    );

    public void handleUpdate(Update update) {
        if (update.hasCallbackQuery()) {
            handleCallback(update.getCallbackQuery());
            return;
        }

        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        var message = update.getMessage();
        Long chatId = message.getChatId();
        String text = message.getText().trim();
        String username = message.getFrom() != null ? message.getFrom().getUserName() : null;

        CommandHandler handler = commandHandlers.get(text);
        if (handler != null) {
            handler.handle(chatId, username);
            return;
        }

        if (text.startsWith("https://")) {
            handleLink(chatId, username, text);
            return;
        }

        sendText(chatId, "Неизвестная команда. Нажми /start для начала работы.");
    }

    private void handleStart(Long chatId, String username) {
        userService.registerOrUpdate(chatId, username);
        sendText(chatId, """
                    Привет! Я помогу отслеживать цены на нужные тебе товары.
                    
                    Скоро здесь появятся команды для добавления ссылок и проверки скидок.""");
    }

    private void handleHelp(Long chatId) {
        sendText(chatId, "Отправь ссылку на товар, чтобы добавить его в вишлист.");
    }

    private void handleLink(Long chatId, String username, String url) {
        if (!VALID_HTTPS_URL.matcher(url).matches()) {
            sendText(chatId, "Некорректная ссылка. Отправь полный адрес товара без пробелов.");
            return;
        }

        User user = userService.registerOrUpdate(chatId, username);
        Optional<WishlistItem> existingItem = wishlistItemService.findByUserAndUrl(chatId, url);

        if (existingItem.isPresent()) {
            sendText(chatId, messageFormatter.formatExistingItem(existingItem.get()));
            return;
        }

        wishlistItemService.saveItem(user, url);
        sendText(chatId, "Товар сохранён в вишлист.");
    }

    private void handleList(Long chatId) {
        List<WishlistItem> items = wishlistItemService.findAllByChatId(chatId);
        if (items.isEmpty()) {
            sendText(chatId, "Список желаний пока пуст.");
            return;
        }

        List<InlineKeyboardRow> rows = items.stream()
                .map(item -> {
                    String label = (item.getTitle() != null && !item.getTitle().isBlank())
                            ? item.getTitle()
                            : item.getUrl().replaceFirst("^https://", "");
                    return new InlineKeyboardRow(InlineKeyboardButton.builder()
                            .text(label)
                            .callbackData("item:" + item.getId())
                            .build());
                })
                .toList();

        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text("Ваши товары:")
                .replyMarkup(InlineKeyboardMarkup.builder().keyboard(rows).build())
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить список товаров в чат {}", chatId, e);
        }
    }

    private void handleCallback(CallbackQuery query) {
        try {
            telegramClient.execute(AnswerCallbackQuery.builder().callbackQueryId(query.getId()).build());
        } catch (TelegramApiException e) {
            log.error("Ошибка подтверждения callback {}", query.getId(), e);
        }

        String data = query.getData();
        if (data == null || !data.startsWith("item:")) {
            return;
        }

        long itemId;
        try {
            itemId = Long.parseLong(data.substring("item:".length()));
        } catch (NumberFormatException e) {
            return;
        }

        Long chatId = query.getMessage().getChatId();
        wishlistItemService.findByIdAndChatId(itemId, chatId).ifPresentOrElse(
                item -> sendText(chatId, messageFormatter.formatItemDetails(item)),
                () -> sendText(chatId, "Товар не найден.")
        );
    }

    private void sendText(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            log.error("Не удалось отправить сообщение в чат {}", chatId, e);
        }
    }
}
