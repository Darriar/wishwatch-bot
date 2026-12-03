package com.example.wishlist.bot;

import com.example.wishlist.service.WishlistItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;

@Component
@RequiredArgsConstructor
@Slf4j
public class TelegramCallbackHandler {

    private final WishlistItemService wishlistItemService;
    private final WishlistMessageFormatter messageFormatter;
    private final WishlistKeyboardBuilder keyboardBuilder;
    private final TelegramSender telegramSender;
    private final ChatStateStore chatStateStore;

    public void handle(CallbackQuery query) {
        telegramSender.answerCallback(query.getId());

        String data = query.getData();
        if (data == null) {
            return;
        }

        String[] parts = data.split(":", 2);
        if (parts.length != 2) {
            return;
        }

        long itemId;
        try {
            itemId = Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            return;
        }

        Long chatId = query.getMessage().getChatId();
        switch (parts[0]) {
            case "item" -> showItemDetails(chatId, itemId);
            case "target" -> updateTargetPrice(chatId, itemId);
            case "notify" -> toggleNotify(chatId, itemId);
            case "delete" -> deleteItem(chatId, itemId);
            default -> log.warn("Неизвестное действие callback: {}", parts[0]);
        }
    }

    private void showItemDetails(Long chatId, Long itemId) {
        wishlistItemService.findById(itemId).ifPresentOrElse(
                item -> telegramSender.sendMessage(
                        chatId,
                        messageFormatter.formatItemDetails(item),
                        keyboardBuilder.buildItemActions(item, true)
                ),
                () -> telegramSender.sendText(chatId, "Товар не найден.")
        );
    }

    private void updateTargetPrice(Long chatId, Long itemId) {
        if (wishlistItemService.findById(itemId).isEmpty()) {
            telegramSender.sendText(chatId, "Товар не найден.");
            return;
        }

        chatStateStore.setAwaitingTargetPrice(chatId, itemId);
        telegramSender.sendText(chatId, "Введите желаемую цену числом (например, 1500 или 49.90):");
    }

    private void toggleNotify(Long chatId, Long itemId) {
        wishlistItemService.toggleNotifyOnAnyDrop(itemId).ifPresentOrElse(
                item -> telegramSender.sendMessage(
                        chatId,
                        messageFormatter.formatItemDetails(item),
                        keyboardBuilder.buildItemActions(item, true)
                ),
                () -> telegramSender.sendText(chatId, "Товар не найден.")
        );
    }

    private void deleteItem(Long chatId, Long itemId) {
        if (wishlistItemService.deleteItem(itemId)) {
            telegramSender.sendText(chatId, "Товар удалён из вишлиста.");
        } else {
            telegramSender.sendText(chatId, "Товар не найден.");
        }
    }
}