package com.example.demo.services;

import com.example.demo.dtos.AdminClientMessage;
import com.example.demo.dtos.ChatMessageResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final SimpMessagingTemplate messagingTemplate;

    public ChatService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void handleResponse(ChatMessageResponse response) {

        String destination = "/topic/chat/" + response.userId;

        System.out.println("[WS-MS] Forwarding chat reply to frontend: " + destination);

        messagingTemplate.convertAndSend(destination, response);
    }

    public void handleForward(AdminClientMessage message) {
        if (message.isFromAdmin()) {
            messagingTemplate.convertAndSend(
                    "/topic/support/user/" + message.getUserId(),
                    message
            );
        } else {
            messagingTemplate.convertAndSend(
                    "/topic/support/admin",
                    message
            );
        }
        System.out.println("[WS-MS] Forwarding chat reply to frontend");
    }
}

