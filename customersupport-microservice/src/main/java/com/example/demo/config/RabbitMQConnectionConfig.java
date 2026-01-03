package com.example.demo.config;

import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;

@Configuration
public class RabbitMQConnectionConfig {

    @Bean
    public ConnectionFactory rabbitConnectionFactory(@Value("${spring.rabbitmq.uri}") String uri) throws NoSuchAlgorithmException, KeyManagementException {
        CachingConnectionFactory factory = new CachingConnectionFactory();
        factory.setUri(uri);
        factory.getRabbitConnectionFactory().useSslProtocol();
        return factory;
    }
}
