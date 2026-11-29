package com.example.wishlist.service;

import com.example.wishlist.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramUpdateService {

    private final UserService userService;
    private final TelegramClient telegramClient;

    public void handleUpdate(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        var message = update.getMessage();
        Long chatId = message.getChatId();
        String text = message.getText().trim();
        String username = message.getFrom() != null ? message.getFrom().getUserName() : null;

        switch (text) {
            case "/start" -> handleStart(chatId, username);
            case "/help" -> sendText(chatId, "Отправь ссылку на товар, чтобы добавить его в вишлист.");
            case "/list" -> sendText(chatId, "Список желаний пока пуст.");
            case String s when s.startsWith("http://") || s.startsWith("https://") ->
                    sendText(chatId, "Поймала ссылку! Скоро научусь сохранять её в базу.");
            default -> sendText(chatId, "Неизвестная команда. Нажми /start для начала работы.");
        }
    }

    private void handleStart(Long chatId, String username) {
        userService.registerOrUpdate(chatId, username);
        sendText(chatId, """
                    Привет! Я помогу отслеживать цены на нужные тебе товары.
                    
                    Скоро здесь появятся команды для добавления ссылок и проверки скидок.""");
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
