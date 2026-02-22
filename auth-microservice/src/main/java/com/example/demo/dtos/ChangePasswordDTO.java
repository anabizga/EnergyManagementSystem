package com.example.demo.dtos;

import com.example.demo.dtos.validators.annotation.ValidPasswod;
import jakarta.validation.constraints.NotBlank;

public class ChangePasswordDTO {

    @NotBlank(message = "old password is required")
    private String oldPassword;

    @NotBlank(message = "new password is required")
    @ValidPasswod
    private String newPassword;

    public ChangePasswordDTO(String oldPassword, String newPassword) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
    }

    public @NotBlank(message = "old password is required") String getOldPassword() {
        return oldPassword;
    }

    public void setOldPassword(@NotBlank(message = "old password is required") String oldPassword) {
        this.oldPassword = oldPassword;
    }

    public @NotBlank(message = "new password is required") @ValidPasswod String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(@NotBlank(message = "new password is required") @ValidPasswod String newPassword) {
        this.newPassword = newPassword;
    }
}
