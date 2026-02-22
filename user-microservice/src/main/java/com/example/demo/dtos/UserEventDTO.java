package com.example.demo.dtos;

public class UserEventDTO {
    private String eventType;
    private String userId;
    private String fullName;

    public UserEventDTO() {
    }

    public UserEventDTO(String eventType, String userId, String fullName) {
        this.eventType = eventType;
        this.userId = userId;
        this.fullName = fullName;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
