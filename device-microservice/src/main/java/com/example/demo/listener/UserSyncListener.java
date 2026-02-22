package com.example.demo.listener;

import com.example.demo.config.UserSyncRabbitConfig;
import com.example.demo.dtos.UserEventDTO;
import com.example.demo.entities.User;
import com.example.demo.services.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserSyncListener {

    private final UserService userService;

    public UserSyncListener(UserService userService) {
        this.userService = userService;
    }

    @RabbitListener(queues = UserSyncRabbitConfig.USER_SYNC_QUEUE)
    public void handleUserSync(UserEventDTO event) throws Exception {
        User user = new User();
        user.setId(UUID.fromString(event.getUserId()));
        user.setName(event.getFullName());

        switch (event.getEventType()) {
            case "USER_CREATED":
                userService.insertUser(user);
                break;

            case "USER_UPDATED":
                userService.updateUser(user);
                break;

            case "USER_DELETED":
                userService.deleteUser(UUID.fromString(event.getUserId()));
                break;
        }
    }
}

