package com.movepilot.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/bookings")
            )
            .authorizeHttpRequests(auth -> auth

                // Public customer booking endpoint
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/bookings"
                ).permitAll()

                // Protected administrator endpoints
                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

                // Deny all other requests for now
                .anyRequest().denyAll()
            );

        return http.build();
    }
}