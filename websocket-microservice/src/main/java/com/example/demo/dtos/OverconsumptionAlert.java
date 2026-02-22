package com.example.demo.dtos;

import java.util.UUID;

public class OverconsumptionAlert {
    public UUID deviceId;
    public UUID userId;
    public double consumption;
    public double maxAllowed;
    public String timestamp;

    public OverconsumptionAlert() {
    }

    public OverconsumptionAlert(UUID deviceId, UUID userId, double consumption, double maxAllowed, String timestamp) {
        this.deviceId = deviceId;
        this.userId = userId;
        this.consumption = consumption;
        this.maxAllowed = maxAllowed;
        this.timestamp = timestamp;
    }

    public UUID getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(UUID deviceId) {
        this.deviceId = deviceId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public double getConsumption() {
        return consumption;
    }

    public void setConsumption(double consumption) {
        this.consumption = consumption;
    }

    public double getMaxAllowed() {
        return maxAllowed;
    }

    public void setMaxAllowed(double maxAllowed) {
        this.maxAllowed = maxAllowed;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
