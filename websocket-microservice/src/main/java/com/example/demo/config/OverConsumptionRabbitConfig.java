package com.example.demo.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OverConsumptionRabbitConfig {
    public static final String SYNC_EXCHANGE = "sync.overconsumption.exchange";
    public static final String QUEUE = "overconsumption.queue";
    public static final String ROUTING_KEY = "overconsumption.sync";

    @Bean
    public DirectExchange dataExchange() {
        return new DirectExchange(SYNC_EXCHANGE);
    }

    @Bean
    public Queue dataQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding dataBinding(Queue dataQueue, DirectExchange dataExchange) {
        return BindingBuilder
                .bind(dataQueue)
                .to(dataExchange)
                .with(ROUTING_KEY);
    }
}
