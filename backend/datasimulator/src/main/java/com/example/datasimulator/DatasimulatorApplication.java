package com.example.datasimulator;

import com.example.datasimulator.service.DeviceReadingProducer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DatasimulatorApplication implements CommandLineRunner {

    private final DeviceReadingProducer producer;

    public DatasimulatorApplication(DeviceReadingProducer producer) {
        this.producer = producer;
    }

    public static void main(String[] args) {
        SpringApplication.run(DatasimulatorApplication.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("Generating batch readings on startup...");
        producer.generateBatchReadings();
        System.out.println("Batch generation completed.");
    }
}
