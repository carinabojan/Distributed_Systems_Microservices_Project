package com.example.demo.rabbitmq;

import com.example.demo.entity.Device;
import com.example.demo.entity.DeviceUser;
import com.example.demo.events.DeviceUserCreatedEvent;
import com.example.demo.events.UserDeleteEvent;
import com.example.demo.repository.DeviceRepository;
import com.example.demo.repository.DeviceUserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeviceUserEventConsumer {

    private final DeviceUserRepository repo;
    private final DeviceRepository deviceRepository;
    private final ObjectMapper mapper;

    public DeviceUserEventConsumer(DeviceUserRepository repo, DeviceRepository deviceRepository,ObjectMapper mapper) {
        this.repo = repo;
        this.deviceRepository = deviceRepository;
        this.mapper = mapper;
    }

    @RabbitListener(queues = "${app.queue.user-to-device-user-created}")
    public void handleUserCreated(String json) {
        try {
            DeviceUserCreatedEvent event = mapper.readValue(json, DeviceUserCreatedEvent.class);

            System.out.println("DEVICE SERVICE RECEIVED USER CREATE: " + event.getUserId());

            repo.save(new DeviceUser(event.getUserId()));

            System.out.println("Known user INSERTED: " + event.getUserId());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @RabbitListener(queues = "${app.queue.user-to-device-user-deleted}")
    public void handleUserDeleted(String json) {
        try {
            UserDeleteEvent event = mapper.readValue(json, UserDeleteEvent.class);

            System.out.println("DEVICE SERVICE RECEIVED USER DELETE: " + event.getUserId());
            List<Device> devices = deviceRepository.findByUserId(event.getUserId());

            for (Device device : devices) {
                device.setUserId(null);
            }
            deviceRepository.saveAll(devices);
            repo.deleteById(event.getUserId());

            System.out.println("Known user DELETED: " + event.getUserId());
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}
