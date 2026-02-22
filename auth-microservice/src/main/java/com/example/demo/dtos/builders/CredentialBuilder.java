package com.example.demo.dtos.builders;

import com.example.demo.dtos.RegisterUserDTO;
import com.example.demo.dtos.CredentialDTO;
import com.example.demo.dtos.UserDTO;
import com.example.demo.entities.Credential;

import java.util.UUID;

public class CredentialBuilder {

    private CredentialBuilder() {
    }

    public static UserDTO toUserInfoDTO(RegisterUserDTO userDTO, UUID authID) {
        return new UserDTO(userDTO.getName(), userDTO.getEmail(), userDTO.getAddress(), userDTO.getAge(), authID);
    }

    public static Credential toEntity(RegisterUserDTO userDTO) {
        return new Credential(userDTO.getUsername(), userDTO.getPassword(), userDTO.getRole());
    }

    public static CredentialDTO toDTO(Credential credential) {
        return new CredentialDTO(credential.getId(), credential.getUsername(), credential.getRole());
    }

}
