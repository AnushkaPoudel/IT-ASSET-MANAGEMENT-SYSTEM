package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.dto.auth.LoginRequestDTO;
import org.app.itassetmanagementsystem.dto.auth.LoginResponseDTO;
import org.app.itassetmanagementsystem.service.auth.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    // ==========================================================
    // Login
    // ==========================================================

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {

        LoginResponseDTO response =
                authenticationService.login(request);

        return ResponseEntity.ok(response);
    }
}