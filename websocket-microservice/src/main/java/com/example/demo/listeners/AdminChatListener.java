package com.example.demo.listeners;

import com.example.demo.config.AdminChatRabbitConfig;
import com.example.demo.dtos.AdminClientMessage;
import com.example.demo.services.ChatService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class AdminChatListener {
    private final ChatService chatService;
    private final ObjectMapper mapper;

    public AdminChatListener(ChatService chatService, ObjectMapper mapper) {
        this.chatService = chatService;
        this.mapper = mapper;
    }

    @RabbitListener(queues = AdminChatRabbitConfig.ADMIN_QUEUE)
    public void onChatResponse(String json) throws JsonProcessingException {
        AdminClientMessage message = mapper.readValue(json, AdminClientMessage.class);

        chatService.handleForward(message);
    }
}
