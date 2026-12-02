package com.example.wishlist.repository;

import com.example.wishlist.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    List<WishlistItem> findAllByUserChatIdOrderByCreatedAtDesc(Long chatId);

    boolean existsByUserChatIdAndUrl(Long chatId, String url);

    Optional<WishlistItem> findByUserChatIdAndUrl(Long chatId, String Url);

    Optional<WishlistItem> findByIdAndUserChatId(Long id, Long chatId);
}
