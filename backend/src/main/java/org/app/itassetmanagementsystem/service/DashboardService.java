package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.AdminDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.EmployeeDashboardDTO;

public interface DashboardService {

    EmployeeDashboardDTO getEmployeeDashboard();

    AdminDashboardDTO getAdminDashboard();
}