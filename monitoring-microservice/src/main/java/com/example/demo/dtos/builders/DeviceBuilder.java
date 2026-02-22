package com.example.demo.dtos.builders;

import com.example.demo.dtos.DeviceEventDTO;
import com.example.demo.entities.Device;

public class DeviceBuilder {

    private DeviceBuilder() {
    }

    public static Device toEntity(DeviceEventDTO deviceEventDTO) {
        if(deviceEventDTO.getUserId() != null){
            return new Device(deviceEventDTO.getId(), deviceEventDTO.getMaxConsumption(), deviceEventDTO.getUserId());
        }
        return new Device(deviceEventDTO.getId(), deviceEventDTO.getMaxConsumption(), null);
    }
}
