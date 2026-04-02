package com.example.rabbit_sender.service;

import com.example.rabbit_sender.config.RabbitConfig;
import com.example.rabbit_sender.config.TelegramConfig;
import com.example.rabbit_sender.domain.CrazyMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class CrazyMessageSenderService {

    private final RabbitTemplate rabbitTemplate;

    public void sendMessage(CrazyMessage message) {
        log.info("sending message {}", message);

        rabbitTemplate.convertAndSend(
            RabbitConfig.MESSAGE_EXCHANGE,
            RabbitConfig.MESSAGE_QUEUE,
            message
        );
    }

}
