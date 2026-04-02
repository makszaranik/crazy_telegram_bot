package com.example.rabbit_sender.domain;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrazyMessage {
    private Long chatId;
    private Long senderId;
    private String senderName;
    private String content;
    private CrazyEventType eventType;
}
