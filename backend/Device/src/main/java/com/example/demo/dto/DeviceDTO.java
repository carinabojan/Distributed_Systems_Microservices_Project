// DeviceDTO.java  (list/summary)
package com.example.demo.dto;

import com.example.demo.entity.Device;
import com.example.demo.entity.DeviceUser;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

import static com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY;

@Setter
@Getter
@NoArgsConstructor
public class DeviceDTO {

    @JsonProperty(access = READ_ONLY)
    private UUID id;

    @NotBlank
    private String name;

    @NotNull
    @Positive
    private Double maxConsumption;

    private UUID userId;   // simple UUID, no nested object

    private String description;

    public static Device toEntity(DeviceDTO dto) {
        Device d = new Device();
        d.setId(dto.getId());
        d.setName(dto.getName());
        d.setMaxConsumption(dto.getMaxConsumption());
        d.setDescription(dto.getDescription());
        d.setUserId(dto.getUserId());
        return d;
    }
}
