package com.example.monitoring.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class Config {

    @Bean
    @Order(1)
    SecurityFilterChain apiChain(HttpSecurity http, Filter filter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/actuator/**").permitAll()

                        // Monitoring endpoints
                        .requestMatchers(HttpMethod.GET,
                                "/monitoring/**").hasAnyRole("ADMIN", "CLIENT")

                        .anyRequest().authenticated()
                ).addFilterAt(filter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
