package com.example.wishlist.service;

import com.example.wishlist.entity.User;
import com.example.wishlist.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User registerOrUpdate(Long chatId, String username) {
        User dbUser = userRepository.findByChatId(chatId)
                .orElseGet(() -> new User(chatId, username));

        if (dbUser.getId() == null) {
            return userRepository.save(dbUser);
        } else {
            dbUser.setUsername(username);
        }

        return dbUser;
    }
}
