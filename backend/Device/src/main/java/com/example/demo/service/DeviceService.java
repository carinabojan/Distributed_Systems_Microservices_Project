package com.example.demo.service;

import com.example.demo.dto.DeviceDTO;
import com.example.demo.dto.constructor.DeviceBuilder;
import com.example.demo.entity.Device;
import com.example.demo.entity.DeviceUser;
import com.example.demo.events.DeviceCreatedEvent;
import com.example.demo.events.DeviceDeletedEvent;
import com.example.demo.rabbitmq.DeviceEventPublisher;
import com.example.demo.repository.DeviceRepository;
import com.example.demo.repository.DeviceUserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DeviceService {

    private final DeviceRepository deviceRepo;
    private final DeviceUserRepository userRepo; // only for validation
    private final DeviceEventPublisher publisher;

    public List<DeviceDTO> getAll() {
        return deviceRepo.findAll()
                .stream()
                .map(DeviceBuilder::toDeviceDTO)
                .toList();
    }

    public DeviceDTO getById(UUID id) {
        Device d = deviceRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Device not found"));
        return DeviceBuilder.toDeviceDTO(d);
    }

    public DeviceDTO create(DeviceDTO dto) {

        Device device = DeviceBuilder.toEntity(dto);

        // validate FK manually
        if (dto.getUserId() != null) {
            if (!userRepo.existsById(dto.getUserId()))
                throw new EntityNotFoundException("User not found in known_users table");
            device.setUserId(dto.getUserId());
        }

        Device saved = deviceRepo.save(device);
        publisher.publishDeviceCreated(new DeviceCreatedEvent(saved.getId()));
        return DeviceBuilder.toDeviceDTO(saved);
    }

    public DeviceDTO update(UUID id, DeviceDTO dto) {

        Device d = deviceRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Device not found"));

        d.setName(dto.getName());
        d.setMaxConsumption(dto.getMaxConsumption());
        d.setDescription(dto.getDescription());

        if (dto.getUserId() != null) {
            if (!userRepo.existsById(dto.getUserId()))
                throw new EntityNotFoundException("User not found in known_users table");
            d.setUserId(dto.getUserId());
        } else {
            d.setUserId(null);
        }

        Device saved = deviceRepo.save(d);
        return DeviceBuilder.toDeviceDTO(saved);
    }

    public void delete(UUID id) {
        if (!deviceRepo.existsById(id))
            throw new EntityNotFoundException("Device not found");

        publisher.publishDeviceDeleted(new DeviceDeletedEvent(id));
        deviceRepo.deleteById(id);
    }

    public List<DeviceDTO> getByUser(UUID userId) {
        return deviceRepo.findByUserId(userId)
                .stream()
                .map(DeviceBuilder::toDeviceDTO)
                .toList();
    }
}