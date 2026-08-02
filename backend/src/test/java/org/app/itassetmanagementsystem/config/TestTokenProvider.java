package org.app.itassetmanagementsystem.config;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.security.JwtService;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestTokenProvider {

    private final TestDataFactory testDataFactory;
    private final JwtService jwtService;

    // ==========================================================
    // Admin Token
    // ==========================================================

    public String getAdminToken() {

        Employee admin = testDataFactory.createAdmin();

        return jwtService.generateToken(admin.getEmail());
    }

    // ==========================================================
    // Manager Token
    // ==========================================================

    public String getManagerToken() {

        Employee admin = testDataFactory.createAdmin();

        Employee manager =
                testDataFactory.createManager(admin);

        return jwtService.generateToken(manager.getEmail());
    }

    // ==========================================================
    // Employee Token
    // ==========================================================

    public String getEmployeeToken() {

        Employee admin =
                testDataFactory.createAdmin();

        Employee manager =
                testDataFactory.createManager(admin);

        Employee employee =
                testDataFactory.createEmployee(manager);

        return jwtService.generateToken(employee.getEmail());
    }
}