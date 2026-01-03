package com.example.demo.listeners;

import com.example.demo.config.OverConsumptionRabbitConfig;
import com.example.demo.dtos.OverconsumptionAlert;
import com.example.demo.services.OverconsumptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OverconsumptionListener {
    private final OverconsumptionService overconsumptionService;
    private final ObjectMapper mapper;

    public OverconsumptionListener(OverconsumptionService overconsumptionService, ObjectMapper mapper) {
        this.overconsumptionService = overconsumptionService;
        this.mapper = mapper;
    }

    @RabbitListener(queues = OverConsumptionRabbitConfig.QUEUE)
    public void onSyncMessage(String json) throws Exception {
        OverconsumptionAlert event = mapper.readValue(json, OverconsumptionAlert.class);

        overconsumptionService.handleAlert(event);
    }

}
