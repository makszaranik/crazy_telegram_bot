package com.example.rabbit_sender.service;

import com.example.rabbit_sender.config.TelegramConfig;
import com.example.rabbit_sender.domain.CrazyEventType;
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
            .eventType(resolveType(message.getText()))
            .build();

        crazyMessage.setContent(constructMessageByType(crazyMessage));

        log.info("sending message {} to queue {}", crazyMessage, MESSAGE_QUEUE);
        rabbitTemplate.convertAndSend(MESSAGE_EXCHANGE, MESSAGE_QUEUE, crazyMessage);
    }

    private CrazyEventType resolveType(String text) {
        return switch (text) {
            case String s when s.startsWith("/start") -> CrazyEventType.START;
            case String s when s.startsWith("/break") -> CrazyEventType.BREAK;
            case String s when s.startsWith("/resume") -> CrazyEventType.RESUME;
            default -> CrazyEventType.MESSAGE;
        };
    }

    private String constructMessageByType(CrazyMessage m) {
        String name = m.getSenderName();
        return switch (m.getEventType()) {
            case START -> "Викладач " + name + " розпочав заняття: " + m.getContent().split(" ")[1];
            case BREAK -> "Викладач " + name + " оголосив перерву на " + m.getContent().split(" ")[1] + " хвилин";
            case RESUME -> "Викладач " + name + " продовжив заняття: " + m.getContent().split(" ")[1];
            case MESSAGE -> "Викладач " + name + ": " + m.getContent();
        };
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
