package com.example.demo.dto;

public record AdminCreateUserRequest(
        String username, String email, String role, String fullName, Integer age,
        String password // include now; if null you’d need the invite flow later
) {}
