package com.example.rabbit_sender.config;

import com.pengrad.telegrambot.TelegramBot;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramConfig {

    @ConfigurationProperties(prefix = "telegram-client")
    public record TelegramBotPropertiesHolder(
        TelegramBot senderBot,
        TelegramBot listenerBot
    ) {
        public record TelegramBot(
            String botUsername,
            String botToken
        ) {
        }
    }

    @Bean
    public TelegramBot listenerBot(TelegramBotPropertiesHolder propertiesHolder) {
        return new TelegramBot(propertiesHolder.listenerBot().botToken());
    }

}
