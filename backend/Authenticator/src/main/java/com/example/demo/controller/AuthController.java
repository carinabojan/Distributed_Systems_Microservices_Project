package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.AuthService;
import com.example.demo.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import org.hibernate.validator.constraints.UUID;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService service;
    private final JwtService jwtService;
    public AuthController(AuthService service, JwtService jwtService) { this.service = service;
        this.jwtService = jwtService;
    }

    @GetMapping("/jwt-verification")
    public ResponseEntity<?> verify(@RequestHeader("Authorization") String header) {
        System.out.println("a ajuns in jwt verification!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
        String external =header.replace("Bearer ", "");
        String userId;
        String userRole;
        try {
            Jws<Claims> parsedToken;
            parsedToken = jwtService.validateToken(external);

            if (parsedToken == null) {
                return null;
            }
            userId = parsedToken.getBody().getSubject();
            userRole = parsedToken.getBody().get("role",String.class);

            System.out.println("userId = " + userId);
            System.out.println("userRole = " + userRole);
        } catch (JwtException e) {
            return ResponseEntity.status(401).body("Invalid or expired token");
        }
        return ResponseEntity.ok().header("Id", userId).header("Role", userRole).build();
}

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest req) {
        System.out.println("in login:::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");
        return ResponseEntity.ok(service.login(req));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthUserResponse> register(
            @RequestBody @jakarta.validation.Valid SignupRequest req) {
        System.out.println("A AJuns in controller la register user simplu ::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");

        return ResponseEntity.status(201).body(service.register(req));
    }

    @PostMapping("/admin/users")
    //@PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthUserResponse> adminCreate(
            @RequestBody @jakarta.validation.Valid AdminCreateUserRequest req) {
        System.out.println("A AJuns in controller la admin/users ::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");
        return ResponseEntity.status(201).body(service.adminCreate(req));
    }

}
