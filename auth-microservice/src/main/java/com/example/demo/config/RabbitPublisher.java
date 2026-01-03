package com.example.demo.config;

import com.example.demo.dtos.CredentialEventDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublisher {
    private final RabbitTemplate rabbitTemplate;

    public RabbitPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(CredentialEventDTO event) {
        rabbitTemplate.convertAndSend(
                CredentialSyncRabbitConfig.SYNC_EXCHANGE,
                "credential.sync",
                event
        );

        System.out.println("[CREDENTIALSYNC] Published event: " + event.getEventType() +
                " for credential " + event.getCredentialId());
    }
}