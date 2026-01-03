package com.example.demo.dtos.builders;

import com.example.demo.dtos.DeviceDTO;
import com.example.demo.entities.Device;

public class DeviceBuilder {

    private DeviceBuilder() {
    }

    public static DeviceDTO toDTO(Device device) {
        if(device.getUser() != null)
            return new DeviceDTO(device.getId(), device.getName(), device.getDescription(), device.getMaxConsumption(), device.getUser().getId(), device.getUser().getName());
        else
            return new DeviceDTO(device.getId(), device.getName(), device.getDescription(), device.getMaxConsumption());
    }

    public static Device toEntity(DeviceDTO deviceDTO) {
        return new Device(deviceDTO.getDescription(), deviceDTO.getMaxConsumption(), null, deviceDTO.getName());
    }

}
