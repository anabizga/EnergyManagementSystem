package com.example.demo.repositories;

import com.example.demo.entities.HourlyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.*;

public interface HourlyConsumptionRepository
        extends JpaRepository<HourlyConsumption, Long> {

    List<HourlyConsumption> findByDeviceIdAndDate(UUID deviceId, LocalDate date);
    Optional<HourlyConsumption> findByDeviceIdAndDateAndHour(UUID deviceId, LocalDate date, int hour);
    List<HourlyConsumption> findByDate(LocalDate date);
}