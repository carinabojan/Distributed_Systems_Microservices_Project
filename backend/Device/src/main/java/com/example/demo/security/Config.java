package com.example.demo.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
    SecurityFilterChain devicesChain(HttpSecurity http, Filter filter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a

                        .requestMatchers("/actuator/**", "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET, "/devices/mine").hasAnyRole("ADMIN", "CLIENT")

                        .requestMatchers(HttpMethod.GET, "/devices/user/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/devices/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/devices/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/devices/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/devices/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .addFilterAt(filter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
