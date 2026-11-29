package com.example.wishlist.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BotMenuInitializer implements ApplicationRunner {

    private final TelegramClient telegramClient;

    @Override
    public void run(ApplicationArguments args) {
        List<BotCommand> commands = List.of(
                new BotCommand("start", "Запустить бота"),
                new BotCommand("list", "Показать мой вишлист"),
                new BotCommand("help", "Справка по командам")
        );

        SetMyCommands setMyCommands = SetMyCommands.builder()
                .commands(commands)
                .scope(new BotCommandScopeDefault())
                .build();

        try {
            telegramClient.execute(setMyCommands);
            log.info("Меню команд бота успешно обновлено");
        } catch (TelegramApiException e) {
            log.error("Не удалось установить меню команд", e);
        }
    }
}