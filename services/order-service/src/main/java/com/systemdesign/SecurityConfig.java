package com.systemdesign;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Minimal security configuration for microservice behind API Gateway
     * - Disables CSRF (needed for cross-service communication)
     * - Disables CORS (API Gateway handles CORS)
     * - Permits all requests (API Gateway handles authentication/authorization)
     * - Stateless session (no session storage in microservice)
     */

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/actuator/**").permitAll() // Health check endpoints
                        .requestMatchers("/h2-console/**").permitAll() // H2 console for development
                        .anyRequest().permitAll() // All requests allowed - API Gateway handles security
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(headers -> headers.frameOptions().disable()) // For H2 console
                .build();
    }
}