// src/main/java/com/example/demo/controller/DeviceController.java
package com.example.demo.controller;

import com.example.demo.dto.DeviceDTO;
import com.example.demo.security.PrincipalInfo;
import com.example.demo.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/devices")
public class DeviceController {

    private final DeviceService service;

    // ADMIN: list all devices
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<DeviceDTO> getAll() {
        return service.getAll();
    }

    // ADMIN or OWNER: view one device
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DeviceDTO getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    // USER: list only my devices (derived from Authentication)
    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('CLIENT','ADMIN')")
    public List<DeviceDTO> getMine(Authentication authentication) {
        var principal = (PrincipalInfo) authentication.getPrincipal();
        UUID currentUserId = principal.id(); // or getId()
        return service.getByUser(currentUserId);
    }


    // ADMIN: create
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public DeviceDTO create(@Valid @RequestBody DeviceDTO dto) {
        return service.create(dto);
    }

    // ADMIN: update
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DeviceDTO update(@PathVariable UUID id, @Valid @RequestBody DeviceDTO dto) {
        return service.update(id, dto);
    }

    // ADMIN: delete
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

}
