package com.example.demo.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MeasurementQueueConfig {

    @Bean
    public Queue ingestQueue() {
        String replica = System.getenv("REPLICA_ID");
        int replicaId = replica == null ? 1 : Integer.parseInt(replica);

        String queueName = "ingest-" + replicaId;
        System.out.println("[Monitoring] Declaring queue: " + queueName);

        return new Queue(queueName, true);
    }
}
