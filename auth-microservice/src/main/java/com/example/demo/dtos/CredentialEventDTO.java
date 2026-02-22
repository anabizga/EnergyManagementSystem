package com.example.demo.dtos;


import java.util.UUID;

public class CredentialEventDTO {
    private String eventType;
    private UUID credentialId;
    private String username;
    private String role;
    private String name;
    private String email;
    private String address;
    private Integer age;

    public CredentialEventDTO() {}

    public CredentialEventDTO(String eventType, UUID credentialId) {
        this.eventType = eventType;
        this.credentialId = credentialId;
    }

    public CredentialEventDTO(String eventType, UUID credentialId, String username, String role) {
        this.eventType = eventType;
        this.credentialId = credentialId;
        this.username = username;
        this.role = role;
    }

    public CredentialEventDTO(String eventType, UUID credentialId, String username, String role, String name, String email, String address, Integer age) {
        this.eventType = eventType;
        this.credentialId = credentialId;
        this.username = username;
        this.role = role;
        this.name = name;
        this.email = email;
        this.address = address;
        this.age = age;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public UUID getCredentialId() {
        return credentialId;
    }

    public void setCredentialId(UUID credentialId) {
        this.credentialId = credentialId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}
