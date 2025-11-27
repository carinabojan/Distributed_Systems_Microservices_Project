package com.example.demo.rabbitmq;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public Queue userToDeviceCreatedQueue(
            @Value("${app.queue.user-to-device-user-created}") String name
    ) {
        return new Queue(name, true);
    }

    @Bean
    public Queue userToDeviceDeletedQueue(
            @Value("${app.queue.user-to-device-user-deleted}") String name
    ) {
        return new Queue(name, true);
    }

    @Bean
    public Queue userToAuthDeletedQueue(@Value("${app.queue.user-to-auth-deleted}") String q) {
        return new Queue(q, true);
    }

}
