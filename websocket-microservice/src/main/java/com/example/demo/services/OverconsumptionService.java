package com.example.demo.services;

import com.example.demo.dtos.OverconsumptionAlert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class OverconsumptionService {

    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public OverconsumptionService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void handleAlert(OverconsumptionAlert alert) {
        System.out.println("[WS-MS] Sending websocket notification for user: " + alert.getUserId());

        String destination = "/topic/overconsumption/user/" + alert.getUserId();

        messagingTemplate.convertAndSend(destination, alert);
    }
}
