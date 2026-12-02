package com.example.wishlist.service;

import com.example.wishlist.entity.User;
import com.example.wishlist.entity.WishlistItem;
import com.example.wishlist.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public Optional<WishlistItem> findByIdAndChatId(Long itemId, Long chatId) {
        return wishlistItemRepository.findByIdAndUserChatId(itemId, chatId);
    }

    @Transactional
    public WishlistItem saveItem(User user,String url) {
        return wishlistItemRepository.save(new WishlistItem(user, url));
    }
}
