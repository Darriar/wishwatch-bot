package com.example.wishlist.bot;

import com.example.wishlist.entity.ItemStatus;
import com.example.wishlist.entity.WishlistItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class WishlistMessageFormatter {

    public String formatNewItemSaved(WishlistItem item) {
        return "Товар сохранён в вишлист.\n\n" + formatItemDetails(item);
    }

    public String formatExistingItem(WishlistItem item) {
        return "Этот товар уже есть в вишлисте:\n\n" + formatItemDetails(item);
    }

    public String formatUpdateTargetPrice(WishlistItem item) {
        return "Желаемая цена сохранена.\n\n" + formatItemDetails(item);
    }

    public String formatItemDetails(WishlistItem item) {
        StringBuilder text = new StringBuilder()
                .append(resolveTitle(item)).append("\n")
                .append("Цена: ").append(formatPrice(item.getCurrentPrice(), item.getCurrency())).append("\n");

        if (item.getTargetPrice() != null) {
            text.append("Желаемая цена: ")
                    .append(formatPrice(item.getTargetPrice(), item.getCurrency()))
                    .append("\n");
        }

        text.append("Статус: ").append(formatStatus(item.getStatus())).append("\n")
                .append("Любое снижение цены: ")
                .append(item.isNotifyOnAnyDrop() ? "уведомлять" : "не уведомлять")
                .append("\n")
                .append("Ссылка: ").append(item.getUrl());

        return text.toString();
    }

    private String resolveTitle(WishlistItem item) {
        if (item.getTitle() != null && !item.getTitle().isBlank()) {
            return item.getTitle();
        }
        return "Без названия";
    }

    private String formatPrice(BigDecimal price, String currency) {
        if (price == null) {
            return "не определена";
        }
        String amount = price.stripTrailingZeros().toPlainString();
        return currency != null ? amount + " " + currency : amount;
    }

    private String formatStatus(ItemStatus status) {
        if (status == null) {
            return "неизвестен";
        }
        return switch (status) {
            case ACTIVE -> "отслеживается";
            case TARGET_REACHED -> "желаемая цена достигнута";
            case PARSE_ERROR -> "ошибка обновления цены";
            case ARCHIVED -> "в архиве";
        };
    }
}