package com.example.demo.repository;

import com.example.demo.entity.Device;
import com.example.demo.entity.DeviceUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DeviceUserRepository extends JpaRepository<DeviceUser, UUID> {
}
