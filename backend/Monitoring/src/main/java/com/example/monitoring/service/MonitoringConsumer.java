package com.example.monitoring.service;

import com.example.monitoring.entity.HourlyEnergy;
import com.example.monitoring.repository.DeviceRepository;
import com.example.monitoring.repository.HourlyEnergyRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoringConsumer {

    private final HourlyEnergyRepository hourlyEnergyRepository;
    private final DeviceRepository deviceRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // one accumulator per device + hour
    private final Map<String, HourAccumulator> accumulators = new ConcurrentHashMap<>();

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // small helper class to keep intermediate sums
    private static class HourAccumulator {
        LocalDateTime hourStart;
        double sum;
        int count;
    }

    public MonitoringConsumer(HourlyEnergyRepository hourlyEnergyRepository,
                              DeviceRepository deviceRepository) {
        this.hourlyEnergyRepository = hourlyEnergyRepository;
        this.deviceRepository = deviceRepository;
    }

    @RabbitListener(queues = "${app.queue.name}")
    public void receiveMessage(String jsonMessage) {
        try {
            Map<String, Object> message = objectMapper.readValue(jsonMessage, Map.class);

            String timestampStr = (String) message.get("timestamp");
            String deviceIdStr = (String) message.get("device_id");
            double measurement = Double.parseDouble(message.get("measurement_value").toString());

            // Convert string → UUID
            UUID deviceId;
            try {
                deviceId = UUID.fromString(deviceIdStr);
            } catch (IllegalArgumentException ex) {
                System.err.println("ERROR: Invalid UUID format: " + deviceIdStr);
                return;
            }

            // 1. check device exists
            if (!deviceRepository.existsById(deviceId)) {
                System.err.println("ERROR: Received data for unknown device id: " + deviceId);
                return;
            }

            // 2. parse timestamp and compute hourStart
            LocalDateTime timestamp = LocalDateTime.parse(timestampStr, FORMATTER);
            LocalDateTime hourStart = timestamp.truncatedTo(ChronoUnit.HOURS);

            // Accumulator key includes UUID
            String key = deviceId + "|" + hourStart;

            // 3. get/create accumulator
            HourAccumulator acc = accumulators.get(key);
            if (acc == null) {
                acc = new HourAccumulator();
                acc.hourStart = hourStart;
                acc.sum = 0.0;
                acc.count = 0;
                accumulators.put(key, acc);
            }

            // 4. update accumulator
            acc.sum += measurement;
            acc.count++;

            System.out.println("Received reading: " + timestampStr +
                    " device=" + deviceId +
                    " value=" + measurement +
                    " -> hourStart=" + hourStart +
                    " (count " + acc.count + "/6)");

            // 5. if we have 6 readings, save hourly value
            if (acc.count == 6) {
                HourlyEnergy hourly = new HourlyEnergy();
                hourly.setDeviceId(deviceId);
                hourly.setHourStart(hourStart);
                hourly.setTotalEnergy(acc.sum);

                hourlyEnergyRepository.save(hourly);

                System.out.println("Saved hourly energy: device=" + deviceId +
                        " hourStart=" + hourStart +
                        " total=" + acc.sum);

                // remove accumulator for next hour
                accumulators.remove(key);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
