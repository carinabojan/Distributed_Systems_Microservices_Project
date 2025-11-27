package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class Config {

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        // Actuator & Swagger (public)
                        .requestMatchers("/auth/swagger-ui/**", "/auth/v3/api-docs/**", "/auth/swagger-ui.html", "/actuator/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/**", "/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/auth/internal/**").permitAll()
                        .requestMatchers("/auth/jwt-verification", "/api/auth/jwt-verification").permitAll()


                        .anyRequest().authenticated()
                );

        return http.build();
    }

}
