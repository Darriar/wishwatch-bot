package com.example.wishlist.service;

import com.example.wishlist.bot.ChatStateStore;
import com.example.wishlist.bot.TelegramCallbackHandler;
import com.example.wishlist.bot.TelegramSender;
import com.example.wishlist.bot.WishlistKeyboardBuilder;
import com.example.wishlist.bot.WishlistMessageFormatter;
import com.example.wishlist.entity.User;
import com.example.wishlist.entity.WishlistItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class TelegramUpdateService {

    private static final Pattern VALID_HTTPS_URL = Pattern.compile("^https://\\S+$");
    private static final BigDecimal MAX_PRICE = new BigDecimal("1000000000000");

    private final UserService userService;
    private final WishlistItemService wishlistItemService;
    private final WishlistMessageFormatter messageFormatter;
    private final WishlistKeyboardBuilder keyboardBuilder;
    private final TelegramSender telegramSender;
    private final ChatStateStore chatStateStore;
    private final TelegramCallbackHandler callbackHandler;

    private final Map<String, CommandHandler> commandHandlers = Map.of(
            "/start", this::handleStart,
            "/help", (chatId, username) -> handleHelp(chatId),
            "/list", (chatId, username) -> handleList(chatId)
    );

    public void handleUpdate(Update update) {
        if (update.hasCallbackQuery()) {
            callbackHandler.handle(update.getCallbackQuery());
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

        Optional<Long> pendingItemId = chatStateStore.getAwaitingTargetPrice(chatId);
        if (pendingItemId.isPresent()) {
            handleTargetPriceInput(chatId, pendingItemId.get(), text);
            return;
        }

        telegramSender.sendText(chatId, "Неизвестная команда. Нажми /start для начала работы.");
    }

    private void handleStart(Long chatId, String username) {
        userService.registerOrUpdate(chatId, username);
        telegramSender.sendText(chatId, """
                Привет! Я помогу отслеживать цены на нужные тебе товары.
                
                Отправь ссылку на товар (начинающуюся с https://), чтобы добавить его в вишлист.""");
    }

    private void handleHelp(Long chatId) {
        telegramSender.sendText(chatId, "Отправь ссылку на товар, чтобы добавить его в вишлист, или нажми /list для просмотра.");
    }

    private void handleLink(Long chatId, String username, String url) {
        if (!VALID_HTTPS_URL.matcher(url).matches()) {
            telegramSender.sendText(chatId, "Некорректная ссылка. Отправь полный адрес товара без пробелов.");
            return;
        }

        User user = userService.registerOrUpdate(chatId, username);
        Optional<WishlistItem> existingItem = wishlistItemService.findByUserAndUrl(chatId, url);

        if (existingItem.isPresent()) {
            WishlistItem item = existingItem.get();
            telegramSender.sendMessage(
                    chatId,
                    messageFormatter.formatExistingItem(item),
                    keyboardBuilder.buildItemActions(item, true)
            );
            return;
        }

        WishlistItem savedItem = wishlistItemService.saveItem(user, url);
        telegramSender.sendMessage(
                chatId, messageFormatter.formatNewItemSaved(savedItem),
                keyboardBuilder.buildItemActions(savedItem, false)
        );
    }

    private void handleList(Long chatId) {
        List<WishlistItem> items = wishlistItemService.findAllByChatId(chatId);
        if (items.isEmpty()) {
            telegramSender.sendText(chatId, "Список желаний пока пуст.");
            return;
        }

        telegramSender.sendMessage(chatId, "Ваши товары:", keyboardBuilder.buildItemsList(items));
    }

    private void handleTargetPriceInput(Long chatId, Long itemId, String text) {
        BigDecimal price = parsePrice(text);
        if (price == null) {
            telegramSender.sendText(chatId, "Некорректная сумма. Введите положительное число");
            return;
        }

        chatStateStore.clear(chatId);
        wishlistItemService.updateTargetPrice(itemId, price).ifPresentOrElse(
                item -> telegramSender.sendMessage(
                        chatId, messageFormatter.formatUpdateTargetPrice(item),
                        keyboardBuilder.buildItemActions(item, true)
                ),
                () -> telegramSender.sendText(chatId, "Товар не найден.")
        );
    }

    private BigDecimal parsePrice(String raw) {
        try {
            BigDecimal price = new BigDecimal(raw.replace(',', '.').replaceAll("\\s+", ""));
            if (price.compareTo(BigDecimal.ZERO) <= 0 || price.compareTo(MAX_PRICE) >= 0) {
                return null;
            }
            return price;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @FunctionalInterface
    private interface CommandHandler {
        void handle(Long chatId, String username);
    }
}