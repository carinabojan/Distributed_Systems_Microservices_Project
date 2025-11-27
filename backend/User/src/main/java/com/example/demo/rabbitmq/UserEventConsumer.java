package com.example.demo.rabbitmq;

import com.example.demo.dto.UserDetailsDTO;
import com.example.demo.events.UserCreatedEvent;
import com.example.demo.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventConsumer {

    private final UserService userService;
    private final ObjectMapper mapper;  // <-- FIX 4: use Spring-managed mapper

    public UserEventConsumer(UserService userService, ObjectMapper mapper) {
        this.userService = userService;
        this.mapper = mapper;  // <-- FIX 4: injected, no new ObjectMapper()
    }

    @RabbitListener(queues = "${app.queue.user-created}")
    public void handleUserCreated(String json) {
        try {
            System.out.println("RAW JSON RECEIVED IN USER-MICRO: " + json);

            // FIX 5: Proper JSON -> Event mapping
            UserCreatedEvent event = mapper.readValue(json, UserCreatedEvent.class);
            System.out.println("USER SERVICE DESERIALIZED EVENT: " + event);

            UserDetailsDTO dto = new UserDetailsDTO(
                    event.getId(),
                    event.getUsername(),
                    event.getEmail(),
                    event.getFullName(),
                    event.getRole(),
                    event.getAge()
            );

            userService.insert(dto);

            System.out.println("USER PROFILE saved for id=" + event.getId());

        } catch (Exception e) {
            System.out.println("ERROR processing UserCreatedEvent:");
            e.printStackTrace();
        }
    }
}
