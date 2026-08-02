package org.app.itassetmanagementsystem.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // ==========================================================
    // Security Filter Chain
    // ==========================================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

                // Disable CSRF for REST APIs
                .csrf(csrf -> csrf.disable())

                // Stateless session (JWT)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                // Endpoint Authorization
                .authorizeHttpRequests(auth -> auth

                        // ======================================================
                        // Public Endpoints
                        // ======================================================

                        .requestMatchers(
                                "/auth/**",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/actuator/**")
                        .permitAll()

                        // ======================================================
                        // Admin Endpoints
                        // ======================================================

                        .requestMatchers(
                                "/admin/**",
                                "/employees/**",
                                "/assets/**")
                        .hasRole("ADMIN")

                        // ======================================================
                        // Manager Endpoints
                        // ======================================================

                        .requestMatchers("/managers/**")
                        .hasRole("MANAGER")

                        // ======================================================
                        // Employee Endpoints
                        // ======================================================

                        .requestMatchers("/requests/**")
                        .hasRole("EMPLOYEE")

                        // ======================================================
                        // Shared Endpoints
                        // ======================================================

                        .requestMatchers("/history/**")
                        .hasAnyRole(
                                "ADMIN",
                                "MANAGER",
                                "EMPLOYEE")

                        // ======================================================
                        // Everything Else
                        // ======================================================

                        .anyRequest()
                        .authenticated())

                // JWT Filter
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)

                // Disable HTTP Basic
                .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }

    // ==========================================================
    // Password Encoder
    // ==========================================================

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // ==========================================================
    // Authentication Manager
    // ==========================================================

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

}