package com.example.demo.controller;
import com.example.demo.dto.UserDTO;
import com.example.demo.dto.UserDetailsDTO;
import com.example.demo.security.PrincipalInfo;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@Validated
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ADMIN: list everyone
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO>> findAll() {
        return ResponseEntity.ok(userService.findUser());
    }

    @PostMapping
    public ResponseEntity<UserDetailsDTO> createUser(@Valid @RequestBody UserDetailsDTO user) {
        System.out.println("Am ajuns in user:::::::::::::::::::::::::::::::::::::::::::::::::::::");
        System.out.println(user);
        UUID id = userService.insert(user);
        UserDetailsDTO created = userService.findUserById(id);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(created);
    }


    // ADMIN: read any user
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDetailsDTO> getPersonById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.findUserById(id));
    }

    //ADMIN: update
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<UserDetailsDTO> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserDetailsDTO dto) {
        return ResponseEntity.ok(userService.update(id, dto));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CLIENT','ADMIN')")
    public ResponseEntity<UserDetailsDTO> getMe(Authentication authentication) {
        PrincipalInfo principal = (PrincipalInfo) authentication.getPrincipal();
        UUID currentUserId = principal.id();
        UserDetailsDTO me = userService.findUserById(currentUserId);
        return ResponseEntity.ok(me);
    }

    // ADMIN: delete
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(@PathVariable UUID id) {
        userService.delete(id);
    }

}
