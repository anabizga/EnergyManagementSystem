package com.example.demo.dtos;

import java.time.LocalDate;
import java.util.UUID;

public class HourlyConsumptionDTO {
    private UUID id;
    private UUID device_id;
    private LocalDate date;
    private int hour;
    private double energyKwh;

    public HourlyConsumptionDTO() {
    }

    public HourlyConsumptionDTO(UUID id, UUID device_id, LocalDate date, int hour, double energyKwh) {
        this.id = id;
        this.device_id = device_id;
        this.date = date;
        this.hour = hour;
        this.energyKwh = energyKwh;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getDevice_id() {
        return device_id;
    }

    public void setDevice_id(UUID device_id) {
        this.device_id = device_id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public double getEnergyKwh() {
        return energyKwh;
    }

    public void setEnergyKwh(double energyKwh) {
        this.energyKwh = energyKwh;
    }
}
