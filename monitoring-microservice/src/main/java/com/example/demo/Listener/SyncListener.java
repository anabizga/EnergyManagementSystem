package com.example.demo.Listener;

import com.example.demo.config.RabbitMQSyncConfig;
import com.example.demo.dtos.DeviceEventDTO;
import com.example.demo.services.DeviceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SyncListener {

    private final DeviceService deviceService;
    private final ObjectMapper mapper;

    public SyncListener( DeviceService deviceService, ObjectMapper mapper) {
        this.deviceService = deviceService;
        this.mapper = mapper;
    }

    @RabbitListener(queues = RabbitMQSyncConfig.MONITORING_SYNC_QUEUE)
    public void onSyncMessage(DeviceEventDTO event) throws Exception {

        switch (event.getEventType()) {
            case "DEVICE_CREATED" -> deviceService.insertDevice(event);
            case "DEVICE_UPDATED" -> deviceService.updateDevice(event);
            case "DEVICE_DELETED" -> deviceService.deleteDevice(event.getId());
            default ->
                    System.out.println("Unknown sync event type: " + event.getEventType());
        }
    }
}
