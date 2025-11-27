package com.example.monitoring.controller;

import com.example.monitoring.dto.HourlyEnergyDTO;
import com.example.monitoring.entity.HourlyEnergy;
import com.example.monitoring.repository.HourlyEnergyRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/monitoring")
public class MonitoringController {

    private final HourlyEnergyRepository repository;

    public MonitoringController(HourlyEnergyRepository repository) {
        this.repository = repository;
    }
    @PreAuthorize("hasAnyRole('CLIENT','ADMIN')")
    @GetMapping("/devices/{deviceId}/energy")
    public List<HourlyEnergyDTO> getEnergyForDay(
            @PathVariable UUID deviceId,
            @RequestParam String day   // yyyy-MM-dd
    ) {
        LocalDate date = LocalDate.parse(day);

        List<HourlyEnergy> readings = repository.findForDay(deviceId, date);

        return readings.stream()
                .map(r -> new HourlyEnergyDTO(
                        r.getHourStart().toString(),
                        r.getTotalEnergy()
                ))
                .toList();
    }
}
