package com.example.demo.config;

import com.example.demo.dtos.AdminClientMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AdminChatPublisher {

    private final RabbitTemplate rabbitTemplate;

    public AdminChatPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendToWebsocket(AdminClientMessage message) {
        rabbitTemplate.convertAndSend(
                AdminChatRabbitConfig.ADMIN_EXCHANGE,
                AdminChatRabbitConfig.ADMIN_ROUTING_KEY,
                message
        );

        System.out.println("[CHAT-ADMIN-MS] Sent message to WebSocket-MS");
    }
}