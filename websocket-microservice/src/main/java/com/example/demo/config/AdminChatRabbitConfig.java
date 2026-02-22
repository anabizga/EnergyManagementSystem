package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminChatRabbitConfig {

    public static final String ADMIN_EXCHANGE = "admin.chat.exchange";
    public static final String ADMIN_QUEUE = "admin.chat.queue";
    public static final String ADMIN_ROUTING_KEY = "admin.chat.message";

    @Bean
    public TopicExchange adminExchange() {
        return new TopicExchange(ADMIN_EXCHANGE);
    }

    @Bean
    public Queue adminQueue() {
        return new Queue(ADMIN_QUEUE, true);
    }

    @Bean
    public Binding adminBinding() {
        return BindingBuilder
                .bind(adminQueue())
                .to(adminExchange())
                .with(ADMIN_ROUTING_KEY);
    }
}
