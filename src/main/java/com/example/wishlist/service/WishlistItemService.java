package com.example.wishlist.service;

import com.example.wishlist.entity.User;
import com.example.wishlist.entity.WishlistItem;
import com.example.wishlist.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WishlistItemService {

    private final WishlistItemRepository wishlistItemRepository;

    @Transactional(readOnly = true)
    public Optional<WishlistItem> findByUserAndUrl(Long chatId, String url) {
        return wishlistItemRepository.findByUserChatIdAndUrl(chatId, url);
    }

    @Transactional(readOnly = true)
    public List<WishlistItem> findAllByChatId(Long chatId) {
        return wishlistItemRepository.findAllByUserChatIdOrderByCreatedAtDesc(chatId);
    }

    @Transactional(readOnly = true)
    public Optional<WishlistItem> findById(Long itemId) {
        return wishlistItemRepository.findById(itemId);
    }

    @Transactional
    public WishlistItem saveItem(User user,String url) {
        return wishlistItemRepository.save(new WishlistItem(user, url));
    }

    @Transactional
    public Optional<WishlistItem> updateTargetPrice(Long itemId, BigDecimal targetPrice) {
        Optional<WishlistItem> optionalItem = wishlistItemRepository.findById(itemId);
        if (optionalItem.isEmpty()) {
            return optionalItem;
        }

        WishlistItem item = optionalItem.get();
        item.setTargetPrice(targetPrice);
        return Optional.of(item);
    }

    @Transactional
    public Optional<WishlistItem> toggleNotifyOnAnyDrop(Long itemId) {
        Optional<WishlistItem> optionalItem = wishlistItemRepository.findById(itemId);
        if (optionalItem.isEmpty())
            return optionalItem;

        WishlistItem item = optionalItem.get();
        boolean previousMode = item.isNotifyOnAnyDrop();
        item.setNotifyOnAnyDrop(!previousMode);
        return Optional.of(item);
    }

    @Transactional
    public boolean deleteItem(Long itemId) {
        if (wishlistItemRepository.findById(itemId).isEmpty())
            return false;

        wishlistItemRepository.deleteById(itemId);
        return true;
    }
}
