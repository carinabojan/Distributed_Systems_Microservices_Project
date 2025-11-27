package com.example.demo.repository;

import com.example.demo.entity.Authenticator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuthRepository extends JpaRepository<Authenticator, UUID> {
    boolean existsByUsernameIgnoreCase(String username);
    boolean existsByEmailIgnoreCase(String email);
    Optional<Authenticator> findByUsernameIgnoreCase(String username);
    Optional<Authenticator> findByEmailIgnoreCase(String email);

    boolean existsById(org.hibernate.validator.constraints.UUID id);
    void deleteById(org.hibernate.validator.constraints.UUID id);
}