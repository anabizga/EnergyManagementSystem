package com.example.demo.Listener;

import com.example.demo.dtos.MeasurementDTO;
import com.example.demo.services.HourlyConsumptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class MeasurementListener {

    private final HourlyConsumptionService monitoringService;
    private final ObjectMapper objectMapper;

    public MeasurementListener(HourlyConsumptionService monitoringService, ObjectMapper objectMapper) {
        this.monitoringService = monitoringService;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "#{ingestQueue.name}")
    public void onIngest(MeasurementDTO dto) {
        monitoringService.processMeasurement(dto);
        System.out.println("[Monitoring Replica] Received: " + dto);
    }

}
