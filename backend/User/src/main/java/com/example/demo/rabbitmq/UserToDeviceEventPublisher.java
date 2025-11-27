package com.example.demo.rabbitmq;

import com.example.demo.events.UserDeleteEvent;
import com.example.demo.events.UserToDeviceUserCreatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserToDeviceEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.queue.user-to-device-user-created}")
    private String queue;

    @Autowired
    private ObjectMapper mapper;

    public void publishUserCreated(UUID userId) {
        try {
            String json = mapper.writeValueAsString(
                    new UserToDeviceUserCreatedEvent(userId)
            );

            rabbitTemplate.convertAndSend(queue, json);

            System.out.println("USER → DEVICE event published for userId = " + userId);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Value("${app.queue.user-to-device-user-deleted}")
    private String queue1;

    public void publishUserDeleted(UUID id) {
        try {
            String json = mapper.writeValueAsString(
                    new UserDeleteEvent(id)
            );

            rabbitTemplate.convertAndSend(queue1, json);

            System.out.println("USER → DEVICE DELETE event published for userId = " + id);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
