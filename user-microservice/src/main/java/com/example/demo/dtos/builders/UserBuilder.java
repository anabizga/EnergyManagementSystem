package com.example.demo.dtos.builders;

import com.example.demo.dtos.UserInfoDTO;
import com.example.demo.entities.User;

public class UserBuilder {

    private UserBuilder() {
    }

    public static UserInfoDTO toUserInfoDTO(User user) {
        return new UserInfoDTO(user.getId(), user.getName(), user.getEmail(), user.getAddress(), user.getAge(), user.getCredential().getId(), user.getCredential().getUsername(), user.getCredential().getRole());
    }
}
