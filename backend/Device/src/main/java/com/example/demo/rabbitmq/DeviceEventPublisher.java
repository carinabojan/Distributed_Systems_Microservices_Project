package com.example.demo.rabbitmq;

import com.example.demo.events.DeviceCreatedEvent;
import com.example.demo.events.DeviceDeletedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeviceEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${app.queue.device-created}")
    private String createdQueue;

    @Value("${app.queue.device-deleted}")
    private String deletedQueue;

    public void publishDeviceCreated(DeviceCreatedEvent event) {
        try {
            String json = mapper.writeValueAsString(event);
            rabbitTemplate.convertAndSend(createdQueue, json);
            System.out.println("Sent DeviceCreated event: " + event.getDeviceId());
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void publishDeviceDeleted(DeviceDeletedEvent event) {
        try {
            String json = mapper.writeValueAsString(event);
            rabbitTemplate.convertAndSend(deletedQueue, json);
            System.out.println("Sent DeviceDeleted event: " + event.getDeviceId());
        } catch (Exception e) { e.printStackTrace(); }
    }
}
