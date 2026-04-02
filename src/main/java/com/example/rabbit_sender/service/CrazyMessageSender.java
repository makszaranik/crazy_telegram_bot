package com.example.rabbit_sender.service;

import com.example.rabbit_sender.config.TelegramConfig;
import com.example.rabbit_sender.domain.CrazyMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;


@Slf4j
@Service
@RequiredArgsConstructor
public class CrazyMessageSender extends TelegramLongPollingBot {

    private final TelegramConfig.TelegramBotPropertiesHolder propertiesHolder;
    private final RabbitTemplate rabbitTemplate;

    public static final String MESSAGE_QUEUE = "crazy.message.queue";
    public static final String MESSAGE_EXCHANGE = "crazy.message.exchange";


    @Override
    public void onUpdateReceived(Update update) {
        Message message = update.getMessage();

        CrazyMessage crazyMessage = CrazyMessage.builder()
            .senderId(message.getFrom().getId())
            .senderName(message.getFrom().getFirstName())
            .content(message.getText())
            .chatId(message.getChatId())
            .build();

        log.info("sending message {} to queue {}", crazyMessage, MESSAGE_QUEUE);
        rabbitTemplate.convertAndSend(MESSAGE_EXCHANGE, MESSAGE_QUEUE, crazyMessage);
    }

    @Override
    public String getBotUsername() {
        return propertiesHolder.senderBot().botUsername();
    }

    @Override
    public String getBotToken() {
        return propertiesHolder.senderBot().botToken();
    }
}
