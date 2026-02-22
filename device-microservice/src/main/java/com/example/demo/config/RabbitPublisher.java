package com.example.demo.config;

import com.example.demo.dtos.DeviceEventDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublisher {

    private final RabbitTemplate rabbitTemplate;

    public RabbitPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(DeviceEventDTO event) {
        rabbitTemplate.convertAndSend(
                DeviceSyncRabbitConfig.SYNC_EXCHANGE,
                "device.sync",
                event
        );

        System.out.println("[DEVICESYNC] Published event: " + event.getEventType() +
                " for device " + event.getId());
    }
}
