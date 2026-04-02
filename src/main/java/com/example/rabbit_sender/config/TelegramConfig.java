package com.example.rabbit_sender.config;

import com.example.rabbit_sender.service.CrazyMessageSender;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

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
    public TelegramBotsApi telegramBotsApi(CrazyMessageSender crazyMessageSender) throws TelegramApiException {
        TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
        telegramBotsApi.registerBot(crazyMessageSender);
        return telegramBotsApi;
    }

}
