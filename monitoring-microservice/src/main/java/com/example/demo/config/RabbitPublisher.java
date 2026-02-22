package com.example.demo.config;

import com.example.demo.dtos.OverconsumptionAlert;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitPublisher {

    private final RabbitTemplate rabbitTemplate;

    public RabbitPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishAlert(OverconsumptionAlert event) {
        rabbitTemplate.convertAndSend(
                OverConsumptionRabbitConfig.OVERCONSUMPTION_EXCHANGE,
                "overconsumption.sync",
                event
        );

        System.out.println("[OVERCONSUMPTION] Sent notification for device: " + event.getDeviceId());
    }
}
