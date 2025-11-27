package com.example.monitoring.rabbitmq;

import com.example.monitoring.entity.Device;
import com.example.monitoring.events.DeviceCreatedEvent;
import com.example.monitoring.events.DeviceDeletedEvent;
import com.example.monitoring.repository.DeviceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class DeviceEventConsumer {

    private final DeviceRepository deviceRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    public DeviceEventConsumer(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @RabbitListener(queues = "${app.queue.device-created}")
    public void handleDeviceCreated(String json) {
        try {
            DeviceCreatedEvent event = mapper.readValue(json, DeviceCreatedEvent.class);

            System.out.println("MONITORING RECEIVED DEVICE CREATE: " + event.getDeviceId());

            deviceRepository.save(new Device(event.getDeviceId()));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @RabbitListener(queues = "${app.queue.device-deleted}")
    public void handleDeviceDeleted(String json) {
        try {
            DeviceDeletedEvent event = mapper.readValue(json, DeviceDeletedEvent.class);

            System.out.println("MONITORING RECEIVED DEVICE DELETE: " + event.getDeviceId());

            deviceRepository.deleteById(event.getDeviceId());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

