package com.example.demo.dtos;

import com.example.demo.dtos.validators.annotation.ValidPasswod;
import com.example.demo.entities.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class RegisterUserDTO {
    private UUID id;
    private UUID credentialId;

    @NotBlank(message = "username is required")
    private String username;

    @NotBlank(message = "password is required")
    @ValidPasswod
    private String password;

    @NotNull(message = "role is required")
    private UserRole role;

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "email is required")
    private String email;

    @NotBlank(message = "address is required")
    private String address;

    @NotNull(message = "age is required")
    private Integer age;

    public RegisterUserDTO() {
    }

    public RegisterUserDTO(String username, String password, UserRole role, String name, String email, String address, Integer age) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.name = name;
        this.email = email;
        this.address = address;
        this.age = age;
    }

    public RegisterUserDTO(UUID id, UUID credentialId, String username, String password, UserRole role, String name, String email, String address, Integer age) {
        this.id = id;
        this.credentialId = credentialId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.name = name;
        this.email = email;
        this.address = address;
        this.age = age;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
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

    public UUID getCredentialId() {
        return credentialId;
    }

    public void setCredentialId(UUID credentialId) {
        this.credentialId = credentialId;
    }
}
