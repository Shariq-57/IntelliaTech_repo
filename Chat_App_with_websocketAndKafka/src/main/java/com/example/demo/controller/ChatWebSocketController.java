package com.example.demo.controller;

import com.example.demo.dto.ChatMessage;
import com.example.demo.service.ChatKafkaProducer;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Controller
public class ChatWebSocketController {

    private final ChatKafkaProducer producer;

    public ChatWebSocketController(ChatKafkaProducer producer) {
        this.producer = producer;
    }

    @MessageMapping("/chat.send")  // client sends to /app/chat.send
    public void send(ChatMessage message) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a"));
        message.setTime(time);   // set String time like "05:23:46 PM"
        producer.send(message);  // publish to Kafka
    }
}
