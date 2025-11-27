package com.example.demo.rabbitmq;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public Queue userToDeviceUserCreatedQueue(
            @Value("${app.queue.user-to-device-user-created}") String queueName) {
        return new Queue(queueName, true);
    }

    @Bean
    public Queue deviceCreatedQueue(@Value("${app.queue.device-created}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Queue deviceDeletedQueue(@Value("${app.queue.device-deleted}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Queue userToDeviceDeletedQueue(@Value("${app.queue.user-to-device-user-deleted}")String q) {
        return new Queue(q, true);
    }
}
