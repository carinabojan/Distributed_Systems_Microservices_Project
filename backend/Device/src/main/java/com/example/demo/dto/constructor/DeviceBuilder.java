package com.example.demo.dto.constructor;

import com.example.demo.dto.DeviceDTO;
import com.example.demo.entity.Device;

public final class DeviceBuilder {

    public static DeviceDTO toDeviceDTO(Device d) {
        DeviceDTO dto = new DeviceDTO();
        dto.setId(d.getId());                            // <— include id
        dto.setName(d.getName());
        dto.setMaxConsumption(d.getMaxConsumption());
        dto.setUserId(d.getUserId());
        dto.setDescription(d.getDescription());
        return dto;
    }

    public static Device toEntity(DeviceDTO dto) {
        Device d = new Device();
        // DO NOT set id here; it’s generated
        d.setName(dto.getName());
        d.setMaxConsumption(dto.getMaxConsumption());
        d.setUserId(dto.getUserId());
        d.setDescription(dto.getDescription());
        return d;
    }
}
