package com.example.demo.services;

import com.example.demo.config.RabbitPublisher;
import com.example.demo.dtos.CredentialEventDTO;
import com.example.demo.dtos.UserDTO;
import com.example.demo.dtos.UserEventDTO;
import com.example.demo.dtos.UserInfoDTO;
import com.example.demo.dtos.builders.UserBuilder;
import com.example.demo.entities.Credential;
import com.example.demo.entities.User;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.CredentialRepository;
import com.example.demo.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final RabbitPublisher rabbitPublisher;
    private final CredentialRepository credentialRepository;

    @Autowired
    public UserService(UserRepository userRepository, RabbitPublisher rabbitPublishe, CredentialRepository credentialRepository) {
        this.userRepository = userRepository;
        this.rabbitPublisher = rabbitPublishe;
        this.credentialRepository = credentialRepository;
    }

    public List<UserInfoDTO> findUsers(String role) {
        List<User> userList = userRepository.findAll();

        return userList.stream()
                .map(UserBuilder::toUserInfoDTO)
                .collect(Collectors.toList());
    }

    public UserInfoDTO findUserById(UUID id, String role) {
        Optional<User> prosumerOptional = userRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }

        User user = prosumerOptional.get();

        return UserBuilder.toUserInfoDTO(user);
    }

    public UserInfoDTO findUserByCredentialId(UUID credentialId) {
        Optional<User> prosumerOptional = userRepository.findByCredentialID(credentialId);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with credential id {} was not found in db", credentialId);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with credential id: " + credentialId);
        }

        return UserBuilder.toUserInfoDTO(prosumerOptional.get());
    }

    public UserInfoDTO insert(CredentialEventDTO userDTO) {
        Credential credential = new Credential(userDTO.getCredentialId(), userDTO.getUsername(), userDTO.getRole());
        System.out.println(credential.getId());
        credentialRepository.save(credential);

        User user = new User(userDTO.getName(), userDTO.getEmail(), userDTO.getAddress(), userDTO.getAge(), credential);
        user = userRepository.save(user);
        LOGGER.debug("User with id {} was inserted in db", user.getId());

        UserEventDTO userEventDTO = new UserEventDTO("USER_CREATED", user.getId().toString(), user.getName());
        rabbitPublisher.publish(userEventDTO);

        return UserBuilder.toUserInfoDTO(user);
    }

    public void deleteUser(CredentialEventDTO eventDTO) {
        Optional<User> prosumerOptional = userRepository.findByCredentialID(eventDTO.getCredentialId());
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with credential id {} was not found in db", eventDTO.getCredentialId());
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with credential id: " + eventDTO.getCredentialId());
        }

        userRepository.delete(prosumerOptional.get());
        credentialRepository.delete(prosumerOptional.get().getCredential());

        UserEventDTO userEventDTO = new UserEventDTO("USER_DELETED", prosumerOptional.get().getId().toString(), prosumerOptional.get().getName());
        rabbitPublisher.publish(userEventDTO);
    }

    public UserInfoDTO update(UUID id, UserDTO user) {
        Optional<User> prosumerOptional = userRepository.findById(id);
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }

        User existingUser = prosumerOptional.get();

        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setAddress(user.getAddress());
        existingUser.setAge(user.getAge());

        userRepository.save(existingUser);

        UserEventDTO userEventDTO = new UserEventDTO("USER_UPDATED", existingUser.getId().toString(), existingUser.getName());
        rabbitPublisher.publish(userEventDTO);

        return UserBuilder.toUserInfoDTO(existingUser);
    }

    public void updateCredential(CredentialEventDTO dto){
        Optional<Credential> prosumerOptional = credentialRepository.findById(dto.getCredentialId());
        if (!prosumerOptional.isPresent()) {
            LOGGER.error("Credential with id {} was not found in db", dto.getCredentialId());
            throw new ResourceNotFoundException(Credential.class.getSimpleName() + " with id: " + dto.getCredentialId());
        }

        Credential credential = prosumerOptional.get();
        credential.setRole(dto.getRole());
        credential.setUsername(dto.getUsername());

        credentialRepository.save(credential);
    }
}
