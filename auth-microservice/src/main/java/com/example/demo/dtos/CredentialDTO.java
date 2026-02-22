package com.example.demo.dtos;

import com.example.demo.entities.UserRole;

import java.util.UUID;

public class CredentialDTO {
    private UUID id;
    private String username;
    private UserRole role;

    public CredentialDTO(UUID id, String username, UserRole role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
