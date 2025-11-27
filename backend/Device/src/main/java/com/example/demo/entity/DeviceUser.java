package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "known_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceUser {

    @Id
    @Column(name = "user_id", nullable = false)
    private UUID userId;
}

