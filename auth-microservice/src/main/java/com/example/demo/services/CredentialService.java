package com.example.demo.services;


import com.example.demo.config.RabbitPublisher;
import com.example.demo.dtos.*;
import com.example.demo.dtos.builders.CredentialBuilder;
import com.example.demo.entities.Credential;
import com.example.demo.handlers.exceptions.model.InvalidCredentialsException;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.handlers.exceptions.model.UserAlreadyExistsException;
import com.example.demo.repositories.CredentialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CredentialService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CredentialService.class);
    private final CredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final RabbitPublisher rabbitPublisher;

    @Autowired
    public CredentialService(CredentialRepository credentialRepository, PasswordEncoder passwordEncoder, RabbitPublisher rabbitPublisher) {
        this.credentialRepository = credentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.rabbitPublisher = rabbitPublisher;
    }

    public List<CredentialDTO> findCredentials() {
        List<Credential> credentialList = credentialRepository.findAll();

        return credentialList.stream()
                .map(CredentialBuilder::toDTO)
                .collect(Collectors.toList());
    }

    public CredentialDTO findCredentialsById(UUID id) {
        Optional<Credential> prosumerOptional = credentialRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in credential-db", id);
            throw new ResourceNotFoundException(Credential.class.getSimpleName() + " with id: " + id);
        }

        Credential createdCredential = prosumerOptional.get();

        return CredentialBuilder.toDTO(createdCredential);
    }

    public RegisterUserDTO insert(RegisterUserDTO userDTO) {
        Optional<Credential> existingUser = credentialRepository.findByUsername(userDTO.getUsername());
        if (existingUser.isPresent()) {
            LOGGER.error("User with username {} already exists in credential-db", userDTO.getUsername());
            throw new UserAlreadyExistsException(Credential.class.getSimpleName() + " with username: " + userDTO.getUsername() + " already exists");
        }

        Credential credential = CredentialBuilder.toEntity(userDTO);
        credential.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        credential = credentialRepository.save(credential);

        UserDTO userInfoDTO = CredentialBuilder.toUserInfoDTO(userDTO, credential.getId());

        userDTO.setCredentialId(credential.getId());

        CredentialEventDTO event = new CredentialEventDTO("CREDENTIAL_CREATED", userDTO.getCredentialId(), userDTO.getUsername(), userDTO.getRole().toString(), userDTO.getName(), userInfoDTO.getEmail(), userDTO.getAddress(), userDTO.getAge());
        rabbitPublisher.publish(event);
        return userDTO;
    }

    public void deleteCredential(UUID id) {
        Optional<Credential> prosumerOptional = credentialRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in credential-db", id);
            throw new ResourceNotFoundException(Credential.class.getSimpleName() + " with id: " + id);
        }

        Credential credential = prosumerOptional.get();

        credentialRepository.delete(credential);
        LOGGER.info("Deleted user {} with id", credential.getUsername(), credential.getId());

        CredentialEventDTO event = new CredentialEventDTO("DELETED_CREATED", id);
        rabbitPublisher.publish(event);
    }

    public Credential login(LoginRequestDTO loginRequestDTO) {
        Optional<Credential> prosumerOptional = credentialRepository.findByUsername(loginRequestDTO.getUsername());

        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with username {} was not found in credential-db", loginRequestDTO.getUsername());
            throw new ResourceNotFoundException(Credential.class.getSimpleName() + " with username: " + loginRequestDTO.getUsername());
        }

        Credential credential = prosumerOptional.get();

        if (!passwordEncoder.matches(loginRequestDTO.getPassword(), credential.getPassword())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        return credential;
    }

    public void changePassword(UUID id, ChangePasswordDTO dto) {
        Optional<Credential> prosumerOptional = credentialRepository.findById(id);

        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in credential-db", id);
            throw new ResourceNotFoundException(Credential.class.getSimpleName() + " with id: " + id);
        }

        Credential credential = prosumerOptional.get();

        if (!passwordEncoder.matches(dto.getOldPassword(), credential.getPassword())) {
            throw new InvalidCredentialsException("Old password does not match");
        }

        credential.setPassword(passwordEncoder.encode(dto.getNewPassword()));

        credentialRepository.save(credential);
        LOGGER.info("Updated password for user {}", credential.getUsername());
    }

    public CredentialDTO updateUserRole(UUID credentialId, UpdateUserRoleDTO dto) {
        Optional<Credential> optionalUser = credentialRepository.findById(credentialId);

        if (optionalUser.isEmpty()) {
            LOGGER.error("User with id {} not found in credential-db", credentialId);
            throw new ResourceNotFoundException(Credential.class.getSimpleName() + " with id: " + credentialId);
        }

        Credential credential = optionalUser.get();
        credential.setRole(dto.getRole());
        credentialRepository.save(credential);

        LOGGER.info("Updated role for user {} to {}", credential.getUsername(), dto.getRole());
        CredentialEventDTO event = new CredentialEventDTO("CREDENTIAL_UPDATED", credentialId, credential.getUsername(), credential.getRole().toString());
        rabbitPublisher.publish(event);

        return CredentialBuilder.toDTO(credential);
    }

}
