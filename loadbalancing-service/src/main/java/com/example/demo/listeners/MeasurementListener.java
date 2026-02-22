package com.example.demo.listeners;

import com.example.demo.config.RabbitMQDataConfig;
import com.example.demo.dtos.MeasurementDTO;
import com.example.demo.services.LoadBalancingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class MeasurementListener {

    private final LoadBalancingService loadBalancingService;
    private final ObjectMapper objectMapper;

    public MeasurementListener(LoadBalancingService loadBalancingService, ObjectMapper objectMapper) {
        this.loadBalancingService = loadBalancingService;
        this.objectMapper = objectMapper;
    }


    @RabbitListener(queues = RabbitMQDataConfig.DATA_QUEUE)
    public void onMeasurementMessage(MeasurementDTO dto) {
        System.out.println("[LoadBalancer] Received measurement DTO: " + dto);
        loadBalancingService.processMeasurement(dto);
    }

}
