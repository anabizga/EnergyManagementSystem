package com.example.demo.listener;

import com.example.demo.config.CredentialSyncRabbitConfig;
import com.example.demo.dtos.CredentialEventDTO;
import com.example.demo.services.UserService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;


@Service
public class CredentialSyncListener {
    private final UserService userService;

    public CredentialSyncListener(UserService userService) {
        this.userService = userService;
    }

    @RabbitListener(queues = CredentialSyncRabbitConfig.CREDENTIAL_SYNC_QUEUE)
    public void handleUserSync(CredentialEventDTO event) throws Exception {

        switch (event.getEventType()) {
            case "CREDENTIAL_CREATED":
                userService.insert(event);
                break;

            case "CREDENTIAL_UPDATED":
                userService.updateCredential(event);
                break;

            case "CREDENTIAL_DELETED":
                userService.deleteUser(event);
                break;
        }
    }
}
