package com.example.wishlist.bot;

import com.example.wishlist.entity.WishlistItem;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Component
public class WishlistKeyboardBuilder {

    public InlineKeyboardMarkup buildItemsList(List<WishlistItem> items) {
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

        return InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();
    }

    public InlineKeyboardMarkup buildItemActions(WishlistItem item, boolean withDelete) {
        String priceLabel = item.getTargetPrice() == null
                ? "Поставить желаемую цену"
                : "Изменить желаемую цену";

        String notifyLabel = item.isNotifyOnAnyDrop()
                ? "Уведомлять о любом снижении: ВКЛ"
                : "Уведомлять о любом снижении: ВЫКЛ";

        List<InlineKeyboardRow> rows = new ArrayList<>();
        rows.add(new InlineKeyboardRow(InlineKeyboardButton.builder()
                .text(priceLabel)
                .callbackData("target:" + item.getId())
                .build()));
        rows.add(new InlineKeyboardRow(InlineKeyboardButton.builder()
                .text(notifyLabel)
                .callbackData("notify:" + item.getId())
                .build()));

        if (withDelete) {
            rows.add(new InlineKeyboardRow(InlineKeyboardButton.builder()
                    .text("Удалить")
                    .callbackData("delete:" + item.getId())
                    .build()));
        }

        return InlineKeyboardMarkup.builder()
                .keyboard(rows)
                .build();
    }
}