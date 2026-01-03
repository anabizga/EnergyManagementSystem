package com.example.demo.listeners;

import com.example.demo.config.ChatWebsocketRabbitConfig;
import com.example.demo.dtos.ChatMessageResponse;
import com.example.demo.services.ChatService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ChatResponseListener {

    private final ChatService chatService;
    private final ObjectMapper mapper;

    public ChatResponseListener(ChatService chatService, ObjectMapper mapper) {
        this.chatService = chatService;
        this.mapper = mapper;
    }

    @RabbitListener(queues = ChatWebsocketRabbitConfig.CHAT_QUEUE)
    public void onChatResponse(String json) throws JsonProcessingException {
        ChatMessageResponse response = mapper.readValue(json, ChatMessageResponse.class);

        chatService.handleResponse(response);
    }
}
