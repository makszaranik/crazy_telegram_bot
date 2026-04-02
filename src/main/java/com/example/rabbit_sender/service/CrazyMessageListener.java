package com.example.rabbit_sender.service;


import com.example.rabbit_sender.config.TelegramConfig;
import com.example.rabbit_sender.domain.CrazyMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrazyMessageListener extends TelegramLongPollingBot {

    private final TelegramConfig.TelegramBotPropertiesHolder propertiesHolder;

    
    @RabbitListener(
        bindings = @QueueBinding(
            value = @Queue(value = CrazyMessageSender.MESSAGE_QUEUE),
            exchange = @Exchange(value = CrazyMessageSender.MESSAGE_EXCHANGE),
            key = CrazyMessageSender.MESSAGE_QUEUE
        )
    )
    private void fetchMessages(CrazyMessage crazyMessage) throws TelegramApiException {
        log.info("message received {}", crazyMessage);

        SendMessage sendMessage = new SendMessage(
            crazyMessage.getChatId().toString(),
            crazyMessage.getContent()
        );

        execute(sendMessage);
    }

    @Override
    public String getBotUsername() {
        return propertiesHolder.listenerBot().botUsername();
    }

    @Override
    public String getBotToken() {
        return propertiesHolder.listenerBot().botToken();
    }

    @Override
    public void onUpdateReceived(Update update) {

    }
}
