package com.example.rabbit_sender.service;

import com.example.rabbit_sender.config.RabbitConfig;
import com.example.rabbit_sender.domain.CrazyMessage;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class CrazyMessageListenerService {

    private final TelegramBot listenerBot;
    private final RabbitTemplate rabbitTemplate;


    @Scheduled(cron = "0/15 * * * * *")
    public void fetchMessageEventScheduled() {
        CrazyMessage message;
        while ((message = (CrazyMessage) rabbitTemplate.receiveAndConvert(RabbitConfig.MESSAGE_QUEUE)) != null) {
            sendMessage(message);
        }
    }

    private void sendMessage(CrazyMessage message) {
        String messageContent = String.format(
            "Викладач %s почав віддалену пару %s",
            message.getSenderName(),
            message.getContent()
        );

        SendMessage sendMessage = new SendMessage(message.getChatId(), messageContent);
        log.info("receiving message {}", message);
        listenerBot.execute(sendMessage);
    }


}
