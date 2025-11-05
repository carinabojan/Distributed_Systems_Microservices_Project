// DeviceDTO.java  (list/summary)
package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

import static com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY;

@Setter
@Getter
@NoArgsConstructor
public class DeviceDTO {
    @JsonProperty(access = READ_ONLY)   // client doesn't need to provide it; we still return it
    private UUID id;
    @NotBlank(message = "Device name is required")
    private String name;

    @NotNull(message = "Max consumption is required")
    @Positive(message = "Max consumption must be positive")
    private Double maxConsumption;
    private UUID userId;
    private String description;

    public DeviceDTO(String name, Double maxConsumption, UUID userId, String description) {
        this.name = name;
        this.maxConsumption = maxConsumption;
        this.userId = userId;
        this.description = description;
    }

}
