package com.example.demo.services;


import com.example.demo.dtos.DeviceEventDTO;
import com.example.demo.dtos.builders.DeviceBuilder;
import com.example.demo.entities.Device;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.DeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final DeviceRepository deviceRepository;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public UUID insertDevice(DeviceEventDTO deviceEventDTO) {
        Device device = DeviceBuilder.toEntity(deviceEventDTO);
        device = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was inserted in db", device.getId());
        return device.getId();
    }

    public void updateDevice(DeviceEventDTO deviceEventDTO) {
        Optional<Device> prosumerOptional = deviceRepository.findById(deviceEventDTO.getId());
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", deviceEventDTO.getId());
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + deviceEventDTO.getId());
        }

        Device device = prosumerOptional.get();
        device.setMaxConsumption(deviceEventDTO.getMaxConsumption());
        if(deviceEventDTO.getUserId() != null){
            device.setUserId(deviceEventDTO.getUserId());
        }

        deviceRepository.save(device);
        LOGGER.debug("Device with id {} was updated in db", device.getId());
    }

    public void deleteDevice(UUID id) {
        Optional<Device> prosumerOptional = deviceRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        deviceRepository.delete(prosumerOptional.get());
    }
}
