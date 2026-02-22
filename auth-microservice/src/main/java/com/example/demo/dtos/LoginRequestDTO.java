package com.example.demo.dtos;

import com.example.demo.dtos.validators.annotation.ValidPasswod;
import jakarta.validation.constraints.NotBlank;

public class LoginRequestDTO {
    @NotBlank(message = "username is required")
    private String username;

    @NotBlank(message = "password is required")
    @ValidPasswod
    private String password;

    public LoginRequestDTO() {
    }

    public @NotBlank(message = "username is required") String getUsername() {
        return username;
    }

    public void setUsername(@NotBlank(message = "username is required") String username) {
        this.username = username;
    }

    public @NotBlank(message = "password is required") @ValidPasswod String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank(message = "password is required") @ValidPasswod String password) {
        this.password = password;
    }
}
