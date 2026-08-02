package org.app.itassetmanagementsystem.controller;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.dto.response.AdminDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.EmployeeDashboardDTO;
import org.app.itassetmanagementsystem.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    // ==========================================================
    // Employee Dashboard
    // ==========================================================

    @GetMapping("/me")
    public ResponseEntity<EmployeeDashboardDTO> getEmployeeDashboard() {

        return ResponseEntity.ok(
                dashboardService.getEmployeeDashboard());
    }

    // ==========================================================
    // Admin Dashboard
    // ==========================================================

    @GetMapping("/admin")
    public ResponseEntity<AdminDashboardDTO> getAdminDashboard() {

        return ResponseEntity.ok(
                dashboardService.getAdminDashboard());
    }
}