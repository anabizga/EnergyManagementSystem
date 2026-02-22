package com.example.demo.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQDataConfig {

    public static final String DATA_EXCHANGE = "data.exchange";
    public static final String DATA_QUEUE = "device.data.queue";
    public static final String DATA_ROUTING_KEY = "device.data";

    @Bean
    public DirectExchange dataExchange() {
        return new DirectExchange(DATA_EXCHANGE);
    }

    @Bean
    public Queue dataQueue() {
        return new Queue(DATA_QUEUE, true);
    }

    @Bean
    public Binding dataBinding(Queue dataQueue, DirectExchange dataExchange) {
        return BindingBuilder
                .bind(dataQueue)
                .to(dataExchange)
                .with(DATA_ROUTING_KEY);
    }
}