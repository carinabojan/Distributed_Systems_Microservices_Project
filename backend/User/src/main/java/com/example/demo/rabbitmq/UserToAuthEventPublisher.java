package com.example.demo.rabbitmq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserToAuthEventPublisher {

    private final RabbitTemplate template;

    @Value("${app.queue.user-to-auth-deleted}")
    private String queue;

    public UserToAuthEventPublisher(RabbitTemplate template) {
        this.template = template;
    }

    public void publishUserDeleted(UUID id) {
        try {
            template.convertAndSend(queue, id.toString());
            System.out.println("Sent USER_DELETED to AUTH = " + id);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

