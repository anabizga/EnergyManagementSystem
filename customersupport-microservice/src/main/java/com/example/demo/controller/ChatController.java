package com.example.demo.controller;

import com.example.demo.config.AdminChatPublisher;
import com.example.demo.config.ChatResponsePublisher;
import com.example.demo.dtos.AdminClientMessage;
import com.example.demo.dtos.ChatMessageResponse;
import com.example.demo.services.CustomerSupportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatResponsePublisher chatResponsePublisher;
    private final CustomerSupportService supportService;
    private final AdminChatPublisher adminChatPublisher;

    public ChatController(ChatResponsePublisher chatResponsePublisher, CustomerSupportService supportService, AdminChatPublisher adminChatPublisher) {
        this.chatResponsePublisher = chatResponsePublisher;
        this.supportService = supportService;
        this.adminChatPublisher = adminChatPublisher;
    }

    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(
            @RequestParam String userId,
            @RequestParam String message
    ) {
        String reply = supportService.handleUserMessage(message);

        ChatMessageResponse response = new ChatMessageResponse(userId, reply);

        chatResponsePublisher.sendToWebsocket(response);

        return ResponseEntity.ok(Map.of("response", reply));
    }

    @PostMapping("/forward")
    public ResponseEntity<?> forwardMessage(@RequestBody AdminClientMessage message){
        adminChatPublisher.sendToWebsocket(message);
        return ResponseEntity.ok().build();
    }

}
