package com.example.demo.service;

import com.example.demo.dto.ChatMessage;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatKafkaConsumer {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatKafkaConsumer(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = "chat-messages", groupId = "chat-group")
    public void consume(ChatMessage message) {
        System.out.println("From Kafka: " + message);

        // Broadcast to all connected clients
        messagingTemplate.convertAndSend("/topic/chat", message);
    }
}
