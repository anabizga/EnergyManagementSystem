package com.example.demo.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class DeviceEventDTO {
    @NotBlank
    private UUID id;

    private Double maxConsumption;

    @NotBlank
    private String eventType;

    private UUID userId;

    public DeviceEventDTO() {
    }

    public DeviceEventDTO(UUID id, Double maxConsumption, String eventType, UUID userId) {
        this.id = id;
        this.maxConsumption = maxConsumption;
        this.eventType = eventType;
        this.userId = userId;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public @NotNull Double getMaxConsumption() {
        return maxConsumption;
    }

    public void setMaxConsumption(@NotNull Double maxConsumption) {
        this.maxConsumption = maxConsumption;
    }

    public @NotBlank String getEventType() {
        return eventType;
    }

    public void setEventType(@NotBlank String eventType) {
        this.eventType = eventType;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }
}
