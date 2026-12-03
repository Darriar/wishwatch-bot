package com.example.wishlist.bot;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatStateStore {

    private final Map<Long, Long> awaitingTargetPriceByChatId = new ConcurrentHashMap<>();

    public void setAwaitingTargetPrice(Long chatId, Long itemId) {
        awaitingTargetPriceByChatId.put(chatId, itemId);
    }

    public Optional<Long> getAwaitingTargetPrice(Long chatId) {
        return Optional.ofNullable(awaitingTargetPriceByChatId.get(chatId));
    }

    public void clear(Long chatId) {
        awaitingTargetPriceByChatId.remove(chatId);
    }
}