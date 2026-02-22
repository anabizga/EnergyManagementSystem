package com.example.demo.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQSyncConfig {

    public static final String SYNC_EXCHANGE = "sync.devices.exchange";
    public static final String MONITORING_SYNC_QUEUE = "monitoring.sync.queue";

    @Bean
    public TopicExchange syncExchange() {
        return new TopicExchange(SYNC_EXCHANGE);
    }

    @Bean
    public Queue monitoringSyncQueue() {
        return new Queue(MONITORING_SYNC_QUEUE, true);
    }

    @Bean
    public Binding monitoringSyncBinding() {
        return BindingBuilder
                .bind(monitoringSyncQueue())
                .to(syncExchange())
                .with("#");
    }
}

