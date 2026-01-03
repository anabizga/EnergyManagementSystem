package com.example.demo.services;

import com.example.demo.dtos.MeasurementDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LoadBalancingService {

    private final RabbitTemplate rabbitTemplate;

    @Value("${loadbalancer.replica-count}")
    private int replicaCount;

    @Value("${loadbalancer.queue-prefix}")
    private String queuePrefix;

    private final AtomicInteger counter = new AtomicInteger(0);

    public LoadBalancingService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void processMeasurement(MeasurementDTO dto) {

        int index = counter.getAndIncrement() % replicaCount;
        int replicaId = index + 1;

        String targetQueue = queuePrefix + replicaId;

        System.out.println("[LoadBalancer] Routing to queue: " + targetQueue);

        rabbitTemplate.convertAndSend(targetQueue, dto);
    }
}
