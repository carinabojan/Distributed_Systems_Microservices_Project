package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.Authenticator;
import com.example.demo.entity.Role;

import com.example.demo.events.UserCreatedEvent;
import com.example.demo.rabbitmq.UserEventPublisher;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;


@Service
public class AuthService {

    private final com.example.demo.repository.AuthRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final WebClient userClient;
    private final UserEventPublisher userEventPublisher;


    public AuthService(com.example.demo.repository.AuthRepository repo,
                       PasswordEncoder encoder,
                       JwtService jwtService,
                       WebClient.Builder builder,
                       @Value("${user-service.base-url}") String userBaseUrl, UserEventPublisher userEventPublisher) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.userEventPublisher = userEventPublisher;
        this.userClient = builder.baseUrl(userBaseUrl).build();
    }

    public TokenResponse login(@Valid LoginRequest req) {
        var user = repo.findByUsernameIgnoreCase(req.usernameOrEmail())
                .or(() -> repo.findByEmailIgnoreCase(req.usernameOrEmail()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (user.getPasswordHash() == null || !encoder.matches(req.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        var token = jwtService.generateToken(
                user.getId().toString(),
                user.getRole()
        );
        System.out.println("de ce nu mergi iar????????????????????????????????????????????????????????");
        return new TokenResponse(token, "Bearer", 3600);
    }

    // ADMIN creates user (credentials in Auth, then profile in User service)
    public AuthUserResponse adminCreate(@Valid AdminCreateUserRequest req) {
        if (repo.existsByUsernameIgnoreCase(req.username()))
            throw new IllegalArgumentException("Username already used");
        if (repo.existsByEmailIgnoreCase(req.email()))
            throw new IllegalArgumentException("Email already used");

        if (req.password() == null || req.password().isBlank()) {
            throw new IllegalArgumentException("Password is required for admin create at the moment.");
        }

        var auth = new Authenticator();
        auth.setUsername(req.username());
        auth.setEmail(req.email());
        auth.setRole(Role.valueOf(req.role().toUpperCase()));
        auth.setPasswordHash(encoder.encode(req.password()));
        auth = repo.save(auth);                                 // UUID generated

        UserDetailsDTO dto = new UserDetailsDTO(auth.getId(), auth.getUsername(), auth.getEmail(), req.fullName(), auth.getRole(), req.age());
        // call User service
        System.out.println("USER ADMIN::::::::::::::::::::::::::::::::::::::::::::::::::: dto: " + dto);
//        userClient.post()
//                .uri("http://traefik:80/users")
//                .header("X-Internal-Request", "yes")
//                .header("Id", auth.getId().toString())
//                .header("Role", auth.getRole().name())
//                .bodyValue(dto)
//                .retrieve()
//                .toBodilessEntity()
//                .block();
        UserCreatedEvent event = new UserCreatedEvent(
                auth.getId(),
                auth.getUsername(),
                auth.getEmail(),
                req.fullName(),
                auth.getRole(),   // <-- stays Role enum
                req.age()
        );

        userEventPublisher.publishUserCreated(event);
        System.out.println("a ajuns raspunsul de admin create :::::::::::::::::::::::::::");
        return new AuthUserResponse(auth.getId(), auth.getUsername(), auth.getEmail(), auth.getRole().name());
    }

    // SELF register (role defaults to CLIENT)
    public AuthUserResponse register(@Valid SignupRequest req) {
        if (repo.existsByUsernameIgnoreCase(req.username()))
            throw new IllegalArgumentException("Username already used");
        if (repo.existsByEmailIgnoreCase(req.email()))
            throw new IllegalArgumentException("Email already used");

        var auth = new Authenticator();
        auth.setUsername(req.username());
        auth.setEmail(req.email());
        auth.setRole(Role.CLIENT);
        auth.setPasswordHash(encoder.encode(req.password()));
        auth = repo.save(auth);                                  // UUID generated

        UserDetailsDTO dto = new UserDetailsDTO(auth.getId(), auth.getUsername(), auth.getEmail(), req.fullName(), auth.getRole(), req.age());

        System.out.println("DTO for adding user::::::::::::::::::::::::::::::::::::::::::::::::::: "+dto);
        try {
            UserCreatedEvent event = new UserCreatedEvent(
                    auth.getId(),
                    auth.getUsername(),
                    auth.getEmail(),
                    req.fullName(),
                    auth.getRole(),   // <-- stays Role enum
                    req.age()
            );

            userEventPublisher.publishUserCreated(event);
        } catch (RuntimeException e) {
            repo.deleteById(auth.getId()); // simple compensation
            throw new IllegalStateException("Failed to create profile in User service", e);
        }

        System.out.println("requestul de la user s a trimissssssssssssssssssssssssssssssssssss");
        return new AuthUserResponse(auth.getId(), auth.getUsername(), auth.getEmail(), auth.getRole().name());
    }

}
