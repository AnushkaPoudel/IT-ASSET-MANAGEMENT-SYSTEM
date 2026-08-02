package org.app.itassetmanagementsystem.service.auth;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.dto.auth.LoginRequestDTO;
import org.app.itassetmanagementsystem.dto.auth.LoginResponseDTO;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.security.JwtService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final JwtService jwtService;

    // ==========================================================
    // Login
    // ==========================================================

    public LoginResponseDTO login(LoginRequestDTO request) {

        authenticationManager.authenticate(

                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword())
        );

        Employee employee = employeeRepository
                .findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Employee not found."));

        String token =
                jwtService.generateToken(employee.getEmail());

        return LoginResponseDTO.builder()
                .token(token)
                .employeeId(employee.getEmployeeId())
                .employeeCode(employee.getEmployeeCode())
                .employeeName(getEmployeeFullName(employee))
                .email(employee.getEmail())
                .role(employee.getRole().name())
                .build();
    }

    // ==========================================================
    // Helper
    // ==========================================================

    private String getEmployeeFullName(Employee employee) {

        String firstName =
                employee.getFirstName() == null
                        ? ""
                        : employee.getFirstName();

        String lastName =
                employee.getLastName() == null
                        ? ""
                        : employee.getLastName();

        return (firstName + " " + lastName).trim();
    }
}