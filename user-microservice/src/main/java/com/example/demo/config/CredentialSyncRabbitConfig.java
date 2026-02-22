package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CredentialSyncRabbitConfig {
    public static final String CREDENTIAL_EXCHANGE = "credential.exchange";
    public static final String CREDENTIAL_SYNC_QUEUE = "credential.user.sync.queue";

    @Bean
    public TopicExchange userExchange() {
        return new TopicExchange(CREDENTIAL_EXCHANGE, true, false);
    }

    @Bean
    public Queue userSyncQueue() {
        return new Queue(CREDENTIAL_SYNC_QUEUE, true);
    }

    @Bean
    public Binding userSyncBinding() {
        return BindingBuilder
                .bind(userSyncQueue())
                .to(userExchange())
                .with("credential.*");
    }
}
