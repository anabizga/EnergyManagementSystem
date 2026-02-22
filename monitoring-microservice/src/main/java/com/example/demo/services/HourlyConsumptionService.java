package com.example.demo.services;

import com.example.demo.config.RabbitPublisher;
import com.example.demo.dtos.HourlyConsumptionDTO;
import com.example.demo.dtos.MeasurementDTO;
import com.example.demo.dtos.OverconsumptionAlert;
import com.example.demo.dtos.builders.HourlyConsumptionBuilder;
import com.example.demo.entities.Device;
import com.example.demo.entities.HourlyConsumption;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.DeviceRepository;
import com.example.demo.repositories.HourlyConsumptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class HourlyConsumptionService {
    private static final Logger LOGGER = LoggerFactory.getLogger(HourlyConsumptionService.class);
    private final HourlyConsumptionRepository repository;
    private final DeviceRepository deviceRepository;
    private final RabbitPublisher rabbitPublisher;

    public HourlyConsumptionService(HourlyConsumptionRepository repository, DeviceRepository deviceRepository, RabbitPublisher rabbitPublisher) {
        this.repository = repository;
        this.deviceRepository = deviceRepository;
        this.rabbitPublisher = rabbitPublisher;
    }

    public void processMeasurement(MeasurementDTO dto) {
        LocalDateTime ts = LocalDateTime.parse(dto.getTimestamp());
        LocalDate date = ts.toLocalDate();
        int hour = ts.getHour();

        Optional<Device> prosumerOptional = deviceRepository.findById(dto.getDevice_id());
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", dto.getDevice_id());
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + dto.getDevice_id());
        }

        HourlyConsumption hc = repository
                .findByDeviceIdAndDateAndHour(dto.getDevice_id(), date, hour)
                .orElseGet(() -> new HourlyConsumption(prosumerOptional.get(), date, hour, 0.0)
                );

        hc.setEnergyKwh(hc.getEnergyKwh() + dto.getMeasurement_value());
        repository.save(hc);

        if(hc.getEnergyKwh() > hc.getDevice().getMaxConsumption()){
            rabbitPublisher.publishAlert(new OverconsumptionAlert(hc.getDevice().getId(), hc.getDevice().getUserId(), hc.getEnergyKwh(), hc.getDevice().getMaxConsumption(), dto.getTimestamp()));
        }
    }

    public List<HourlyConsumptionDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(HourlyConsumptionBuilder::toDTO)
                .toList();
    }

    public List<HourlyConsumptionDTO> getByDate(LocalDate date) {

        List<HourlyConsumption> list = repository.findByDate(date);

        if (list.isEmpty()) {
            LOGGER.warn("No hourly consumption entries found for date {}", date);
        }

        return list.stream()
                .map(HourlyConsumptionBuilder::toDTO)
                .toList();
    }

    public List<HourlyConsumptionDTO> getByDeviceIdAndDate(UUID deviceId, LocalDate date) {

        List<HourlyConsumption> list = repository.findByDeviceIdAndDate(deviceId, date);

        if (list.isEmpty()) {
            LOGGER.warn("No hourly consumption found for device {} on date {}", deviceId, date);
        }

        return list.stream()
                .map(HourlyConsumptionBuilder::toDTO)
                .toList();
    }
}
