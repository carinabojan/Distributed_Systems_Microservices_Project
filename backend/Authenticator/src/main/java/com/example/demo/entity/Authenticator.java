package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.util.UUID;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "auth_users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_auth_username", columnNames = "username"),
                @UniqueConstraint(name = "uk_auth_email",    columnNames = "email")
        })

public class Authenticator {
    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @NotBlank
    @Column(nullable = false, length = 50)
    private String username;

    @NotBlank
    @Email
    @Column(nullable = false, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private Role role;

    /** Store a BCRYPT/ARGON2 HASH here, never the plain password */
    @NotBlank
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;
}
