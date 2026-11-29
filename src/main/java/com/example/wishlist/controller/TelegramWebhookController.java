package com.example.wishlist.controller;

import com.example.wishlist.service.TelegramUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.telegram.telegrambots.meta.api.objects.Update;

@RestController
@RequiredArgsConstructor
public class TelegramWebhookController {

    private final TelegramUpdateService updateService;

    @PostMapping("${telegram.bot.webhook-path}")
    public ResponseEntity<Void> onUpdateReceived(@RequestBody Update update) {
        updateService.handleUpdate(update);
        return ResponseEntity.ok().build();
    }
}