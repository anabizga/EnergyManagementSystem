package com.example.demo.config;

import com.example.demo.dtos.UserEventDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublisher {
    private final RabbitTemplate rabbitTemplate;

    public RabbitPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(UserEventDTO event) {
        rabbitTemplate.convertAndSend(
                UserSyncRabbitConfig.SYNC_EXCHANGE,
                "user.sync",
                event
        );

        System.out.println("[USERSYNC] Published event: " + event.getEventType() +
                " for user " + event.getUserId());
    }
}
