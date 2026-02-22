package com.example.demo.services;

import com.example.demo.entities.User;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUserById(UUID id) {
        Optional<User> user = userRepository.findById(id);
        if(!user.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }
        return user.get();
    }

    public User insertUser(User user) {
        User newUser = userRepository.save(user);
        LOGGER.debug("User with id {} was inserted in db", newUser.getId());
        return newUser;

    }

    public User updateUser(User user) {
        Optional<User> existingUser = userRepository.findById(user.getId());
        if(!existingUser.isPresent()) {
            LOGGER.error("User with id {} was not found in db", user.getId());
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + user.getId());
        }

        existingUser.get().setName(user.getName());

        User newUser = userRepository.save(user);
        LOGGER.debug("User with id {} was updated in db", newUser.getId());
        return newUser;
    }

    public void deleteUser(UUID id) {
        Optional<User> user = userRepository.findById(id);
        if(!user.isPresent()) {
            LOGGER.error("User with id {} was not found in db", id);
            throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
        }
        userRepository.delete(user.get());
        LOGGER.error("User with id {} was deleted from db", id);
    }
}
