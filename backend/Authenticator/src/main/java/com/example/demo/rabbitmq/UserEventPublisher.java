package com.example.demo.rabbitmq;

import com.example.demo.events.UserCreatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper mapper;

    @Value("${app.queue.user-created}")
    private String userCreatedQueue;

    public UserEventPublisher(RabbitTemplate rabbitTemplate, ObjectMapper mapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.mapper = mapper;
    }

    public void publishUserCreated(UserCreatedEvent event) {
        try {
            String json = mapper.writeValueAsString(event);
            rabbitTemplate.convertAndSend(userCreatedQueue, json);
            System.out.println("Published USER_CREATED event: " + event.getId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

