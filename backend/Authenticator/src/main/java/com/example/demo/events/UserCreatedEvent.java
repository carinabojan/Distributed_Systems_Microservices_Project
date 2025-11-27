package com.example.demo.events;

import com.example.demo.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCreatedEvent {
    private UUID id;
    private String username;
    private String email;
    private String fullName;
    private Role role;       // stays Role enum
    private int age;
}
