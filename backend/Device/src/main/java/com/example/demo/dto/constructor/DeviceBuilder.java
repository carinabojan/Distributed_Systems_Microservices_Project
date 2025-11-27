package com.example.demo.dto.constructor;

import com.example.demo.dto.DeviceDTO;
import com.example.demo.entity.Device;

public class DeviceBuilder {

    public static DeviceDTO toDeviceDTO(Device d) {
        DeviceDTO dto = new DeviceDTO();
        dto.setId(d.getId());
        dto.setName(d.getName());
        dto.setMaxConsumption(d.getMaxConsumption());
        dto.setDescription(d.getDescription());
        dto.setUserId(d.getUserId());
        return dto;
    }

    public static Device toEntity(DeviceDTO dto) {
        Device d = new Device();
        d.setId(dto.getId());
        d.setName(dto.getName());
        d.setMaxConsumption(dto.getMaxConsumption());
        d.setDescription(dto.getDescription());
        return d;
    }
}
