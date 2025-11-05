package com.example.demo.dto;

import jakarta.validation.constraints.*;

public record SignupRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank String password,
        @NotBlank @Size(max = 100) String fullName,
        @NotNull @Min(0) Integer age
) {}
