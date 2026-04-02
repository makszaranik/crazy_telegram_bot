package com.example.rabbit_sender.controller;

import com.example.rabbit_sender.config.TelegramConfig;
import com.example.rabbit_sender.domain.CrazyMessage;
import com.example.rabbit_sender.service.CrazyMessageListenerService;
import com.example.rabbit_sender.service.CrazyMessageSenderService;
import com.github.kshashov.telegram.api.TelegramMvcController;
import com.github.kshashov.telegram.api.bind.annotation.BotController;
import com.github.kshashov.telegram.api.bind.annotation.BotRequest;
import com.pengrad.telegrambot.model.Message;
import lombok.RequiredArgsConstructor;

@BotController
@RequiredArgsConstructor
public class SenderBotController implements TelegramMvcController{

    private final CrazyMessageSenderService crazyMessageSenderService;
    private final TelegramConfig.TelegramBotPropertiesHolder telegramBotPropertiesHolder;
    private final CrazyMessageListenerService crazyMessageListenerService;


    @BotRequest(value = "**")
    public void allMessagesHandler(Message raw) {
        CrazyMessage message = CrazyMessage.builder()
            .chatId(raw.chat().id())
            .senderName(raw.from().firstName())
            .senderId(raw.from().id())
            .content(raw.text())
            .build();

        crazyMessageSenderService.sendMessage(message);
    }


    @BotRequest("/begin")
    public void beginHandler(Message raw) {
        CrazyMessage message = CrazyMessage.builder()
            .chatId(raw.chat().id())
            .senderName(raw.from().firstName())
            .senderId(raw.from().id())
            .content("starting lecture")
            .build();

        crazyMessageSenderService.sendMessage(message);
        crazyMessageListenerService.fetchMessageEventScheduled();
    }

    @BotRequest("/break")
    public void breakHandler(Message raw) {
        CrazyMessage message = CrazyMessage.builder()
            .chatId(raw.chat().id())
            .senderName(raw.from().firstName())
            .senderId(raw.from().id())
            .content("break 15 minutes")
            .build();

        crazyMessageSenderService.sendMessage(message);
    }

    @BotRequest("/resume")
    public void resumeHandler(Message raw) {
        CrazyMessage message = CrazyMessage.builder()
            .chatId(raw.chat().id())
            .senderName(raw.from().firstName())
            .senderId(raw.from().id())
            .content("resume lecture")
            .build();

        crazyMessageSenderService.sendMessage(message);
    }

    @Override
    public String getToken() {
        return telegramBotPropertiesHolder.senderBot().botToken();
    }
}
