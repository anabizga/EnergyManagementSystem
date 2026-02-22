package com.example.demo.dtos;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class DeviceDTO {
    private UUID id;

    @NotBlank
    private String name;

    @NotBlank
    private String description;

    @NotNull
    private Double maxConsumption;

    private UUID userId;

    private String userName;

    public DeviceDTO() {
    }

    public DeviceDTO(String name, String description, Double maxConsumption, UUID userId, String userName) {
        this.name = name;
        this.description = description;
        this.maxConsumption = maxConsumption;
        this.userId = userId;
        this.userName = userName;
    }

    public DeviceDTO(UUID id, String name, String description, Double maxConsumption, UUID userId, String userName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.maxConsumption = maxConsumption;
        this.userId = userId;
        this.userName = userName;
    }

    public DeviceDTO(UUID id, String name, String description, Double maxConsumption) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.maxConsumption = maxConsumption;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public @NotBlank String getName() {
        return name;
    }

    public void setName(@NotBlank String name) {
        this.name = name;
    }

    public @NotBlank String getDescription() {
        return description;
    }

    public void setDescription(@NotBlank String description) {
        this.description = description;
    }

    public @NotNull Double getMaxConsumption() {
        return maxConsumption;
    }

    public void setMaxConsumption(@NotNull Double maxConsumption) {
        this.maxConsumption = maxConsumption;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
