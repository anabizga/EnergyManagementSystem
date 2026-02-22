package com.example.demo.dtos;

import com.example.demo.entities.UserRole;
import jakarta.validation.constraints.NotBlank;

public class UpdateUserRoleDTO {
    @NotBlank
    private UserRole role;

    public UpdateUserRoleDTO(UserRole role) {
        this.role = role;
    }

    public @NotBlank UserRole getRole() {
        return role;
    }

    public void setRole(@NotBlank UserRole role) {
        this.role = role;
    }
}
