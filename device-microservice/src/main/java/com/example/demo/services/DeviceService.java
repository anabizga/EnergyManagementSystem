package com.example.demo.services;


import com.example.demo.config.RabbitPublisher;
import com.example.demo.dtos.DeviceDTO;
import com.example.demo.dtos.DeviceEventDTO;
import com.example.demo.dtos.builders.DeviceBuilder;
import com.example.demo.entities.Device;
import com.example.demo.entities.User;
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
    private final RabbitPublisher rabbitPublisher;
    private final UserService userService;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository, RabbitPublisher rabbitPublisher, UserService userService) {
        this.deviceRepository = deviceRepository;
        this.rabbitPublisher = rabbitPublisher;
        this.userService = userService;
    }

    public List<DeviceDTO> findDevices() {
        List<Device> deviceList = deviceRepository.findAll();
        return deviceList.stream()
                .map(DeviceBuilder::toDTO)
                .collect(Collectors.toList());
    }

    public DeviceDTO findDeviceById(UUID id) {
        Optional<Device> prosumerOptional = deviceRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        return DeviceBuilder.toDTO(prosumerOptional.get());
    }

    public List<DeviceDTO> findDeviceByUserId(UUID userId) {
        List<Device> devices = deviceRepository.findByUserId(userId);
        if (devices.isEmpty()) {
            LOGGER.error("There were 0 devices found for user {}", userId);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with user_id: " + userId);
        }
        return devices.stream()
                .map(DeviceBuilder::toDTO)
                .collect(Collectors.toList());
    }

    public UUID insert(DeviceDTO deviceDTO) {
        Device device = DeviceBuilder.toEntity(deviceDTO);
        device = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was inserted in db", device.getId());

        DeviceEventDTO deviceEventDTO = null;

        if(device.getUser()==null){
            deviceEventDTO = new DeviceEventDTO(device.getId(), device.getMaxConsumption(), "DEVICE_CREATED", null);
        } else {
            deviceEventDTO = new DeviceEventDTO(device.getId(), device.getMaxConsumption(), "DEVICE_CREATED", device.getUser().getId());
        }
        rabbitPublisher.publish(deviceEventDTO);

        return device.getId();
    }

    public void deleteDevice(UUID id) {
        Optional<Device> prosumerOptional = deviceRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }
        Device device = prosumerOptional.get();
        deviceRepository.delete(device);

        DeviceEventDTO deviceEventDTO = null;

        if(device.getUser()==null){
            deviceEventDTO = new DeviceEventDTO(device.getId(), device.getMaxConsumption(), "DEVICE_CREATED", null);
        } else {
            deviceEventDTO = new DeviceEventDTO(device.getId(), device.getMaxConsumption(), "DEVICE_CREATED", device.getUser().getId());
        }
        rabbitPublisher.publish(deviceEventDTO);
    }

    public void deleteDevicesByUserId(UUID userId) {
        List<Device> devices = deviceRepository.findByUserId(userId);
        if (devices.isEmpty()) {
            LOGGER.error("There were 0 devices found for user {}", userId);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with user_id: " + userId);
        }

        for(Device device: devices){
            device.setUser(null);
            deviceRepository.save(device);
        }
    }

    public DeviceDTO update(UUID id, DeviceDTO deviceDTO) {
        Optional<Device> prosumerOptional = deviceRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }

        Device existingDevice = prosumerOptional.get();

        existingDevice.setName(deviceDTO.getName());
        existingDevice.setDescription(deviceDTO.getDescription());

        User user = userService.getUserById(deviceDTO.getUserId());
        existingDevice.setUser(user);
        existingDevice.setMaxConsumption(deviceDTO.getMaxConsumption());

        deviceRepository.save(existingDevice);

        DeviceEventDTO deviceEventDTO = null;

        if(existingDevice.getUser()==null){
            deviceEventDTO = new DeviceEventDTO(existingDevice.getId(), existingDevice.getMaxConsumption(), "DEVICE_UPDATED", null);
        } else {
            deviceEventDTO = new DeviceEventDTO(existingDevice.getId(), existingDevice.getMaxConsumption(), "DEVICE_UPDATED", existingDevice.getUser().getId());
        }
        rabbitPublisher.publish(deviceEventDTO);

        return DeviceBuilder.toDTO(existingDevice);
    }

    public DeviceDTO assignUser(UUID deviceId, UUID userId) {
        Optional<Device> prosumerOptional = deviceRepository.findById(deviceId);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", deviceId);
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + deviceId);
        }

        Device existingDevice = prosumerOptional.get();

        User user = userService.getUserById(userId);
        existingDevice.setUser(user);

        deviceRepository.save(existingDevice);

        DeviceEventDTO deviceEventDTO = null;

        if(existingDevice.getUser()==null){
            deviceEventDTO = new DeviceEventDTO(existingDevice.getId(), existingDevice.getMaxConsumption(), "DEVICE_UPDATED", null);
        } else {
            deviceEventDTO = new DeviceEventDTO(existingDevice.getId(), existingDevice.getMaxConsumption(), "DEVICE_UPDATED", existingDevice.getUser().getId());
        }
        rabbitPublisher.publish(deviceEventDTO);

        return DeviceBuilder.toDTO(existingDevice);
    }
}
