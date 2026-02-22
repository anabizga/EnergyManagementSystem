package com.example.demo.config;

import com.example.demo.dtos.ChatMessageResponse;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatResponsePublisher {

    private final RabbitTemplate rabbitTemplate;

    public ChatResponsePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendToWebsocket(ChatMessageResponse response) {
        rabbitTemplate.convertAndSend(
                ChatRabbitConfig.CHAT_EXCHANGE,
                ChatRabbitConfig.CHAT_ROUTING_KEY,
                response
        );

        System.out.println("[CHAT-MS] Sent response to WebSocket-MS");
    }
}
