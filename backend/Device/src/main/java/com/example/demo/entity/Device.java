package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Entity
@Table(name = "devices",
        uniqueConstraints = {
                @UniqueConstraint(name="uk_device_name", columnNames = {"user_id", "name"})
        })
public class Device {

    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "max_consumption", nullable = false)
    private Double maxConsumption;

    // soft foreign key to the User microservice
    @JdbcTypeCode(SqlTypes.UUID)
    @Column(name = "user_id")  // nullable -> device can be unassigned
    private UUID userId;

    @Column(length = 255)
    private String description;
}