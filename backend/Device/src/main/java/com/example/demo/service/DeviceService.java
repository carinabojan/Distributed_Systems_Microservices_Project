package com.example.demo.service;

import com.example.demo.dto.DeviceDTO;
import com.example.demo.dto.constructor.DeviceBuilder;
import com.example.demo.entity.Device;
import com.example.demo.repository.DeviceRepository;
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

    private final DeviceRepository repo;

    public List<DeviceDTO> getAll() {
        return repo.findAll()
                .stream()
                .map(DeviceBuilder::toDeviceDTO)
                .toList();
    }

    public DeviceDTO getById(UUID id) {
        Device d = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Device not found"));
        return DeviceBuilder.toDeviceDTO(d);
    }

    public DeviceDTO create(DeviceDTO dto) {
        Device device = DeviceBuilder.toEntity(dto);
        Device saved = repo.save(device);
        return DeviceBuilder.toDeviceDTO(saved);
    }

    public DeviceDTO update(UUID id, DeviceDTO dto) {
        Device d = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Device not found"));
        d.setName(dto.getName());
        d.setMaxConsumption(dto.getMaxConsumption());
        d.setDescription(dto.getDescription());
        d.setUserId(dto.getUserId());
        Device saved = repo.save(d);
        return DeviceBuilder.toDeviceDTO(saved);
    }

    public void delete(UUID id) {
        if (!repo.existsById(id)) {
            throw new EntityNotFoundException("Device not found");
        }
        repo.deleteById(id);
    }

    public List<DeviceDTO> getByUser(UUID userId) {
        return repo.findByUserId(userId)
                .stream()
                .map(DeviceBuilder::toDeviceDTO)
                .toList();
    }
}
