package com.example.datasimulator.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class DeviceReadingProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();

    @Value("${app.queue.name}")
    private String queueName;

    @Value("${simulator.device-id}")
    private String deviceId;

    // base load for simulation
    private double baseLoad = 0.5;

    public DeviceReadingProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Generates a batch of readings at once with timestamps separated by 10 minutes.
     */
    public void generateBatchReadings() {
        try {
            int totalReadings = 144; // 24h * 6 readings/hour

            LocalDateTime timestamp = LocalDateTime.now().minusMinutes(totalReadings * 10L);

            for (int i = 0; i < totalReadings; i++) {

                // fluctuate load slightly
                double fluctuation = (random.nextDouble() - 0.5) * 0.1;
                baseLoad = Math.max(0.1, baseLoad + fluctuation);

                Map<String, Object> data = new HashMap<>();
                data.put("timestamp", timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                data.put("measurement_value", baseLoad);
                data.put("device_id", deviceId);

                String jsonString = objectMapper.writeValueAsString(data);
                rabbitTemplate.convertAndSend(queueName, jsonString);

                System.out.println("Sent message: " + data);

                // move timestamp forward 10 minutes
                timestamp = timestamp.plusMinutes(10);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
