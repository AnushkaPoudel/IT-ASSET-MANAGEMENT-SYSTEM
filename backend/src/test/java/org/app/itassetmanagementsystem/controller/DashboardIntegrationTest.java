package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.config.TestDataFactory;
import org.app.itassetmanagementsystem.config.TestTokenProvider;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;


import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DashboardIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestDataFactory testDataFactory;

    @Autowired
    private TestTokenProvider tokenProvider;

    private Employee employee;

    @BeforeEach
    void setup() throws Exception {

        employee = testDataFactory.createEmployee();

        AssetAssignment assignment =
                integrationHelper.completeNewAssetWorkflow(employee);

        employee = assignment.getEmployee();
    }

    // ==========================================================
    // Employee Dashboard
    // ==========================================================

    @Test
    void shouldReturnEmployeeDashboard() throws Exception {

        mockMvc.perform(
                        get("/dashboard/employee/{id}",
                                employee.getEmployeeId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                tokenProvider.getEmployeeToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.employeeId")
                        .value(employee.getEmployeeId()))

                .andExpect(jsonPath("$.employeeCode")
                        .value(employee.getEmployeeCode()))

                .andExpect(jsonPath("$.activeAssignments")
                        .isArray())

                .andExpect(jsonPath("$.recentRequests")
                        .isArray());
    }

    @Test
    void shouldReturnEmployeePendingRequestCount() throws Exception {

        mockMvc.perform(
                        get("/dashboard/employee/{id}",
                                employee.getEmployeeId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                tokenProvider.getEmployeeToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.pendingRequestCount")
                        .exists());
    }

    @Test
    void shouldReturnEmployeeCompletedRequestCount() throws Exception {

        mockMvc.perform(
                        get("/dashboard/employee/{id}",
                                employee.getEmployeeId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                tokenProvider.getEmployeeToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.completedRequestCount")
                        .exists());
    }

    // ==========================================================
    // Admin Dashboard
    // ==========================================================

    @Test
    void shouldReturnAdminDashboard() throws Exception {

        mockMvc.perform(
                        get("/dashboard/admin")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                tokenProvider.getAdminToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.totalEmployees")
                        .exists())

                .andExpect(jsonPath("$.totalAssets")
                        .exists())

                .andExpect(jsonPath("$.availableAssets")
                        .exists())

                .andExpect(jsonPath("$.assignedAssets")
                        .exists())

                .andExpect(jsonPath("$.activeAssignments")
                        .exists())

                .andExpect(jsonPath("$.warrantyReport")
                        .isArray())

                .andExpect(jsonPath("$.damagedAssetsList")
                        .isArray());
    }

    @Test
    void shouldReturnWarrantyReport() throws Exception {

        mockMvc.perform(
                        get("/dashboard/admin")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                tokenProvider.getAdminToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.warrantyReport")
                        .isArray());
    }

    @Test
    void shouldReturnDamagedAssetsList() throws Exception {

        mockMvc.perform(
                        get("/dashboard/admin")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                tokenProvider.getAdminToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.damagedAssetsList")
                        .isArray());
    }

    @Test
    void shouldReturnAssetStatistics() throws Exception {

        mockMvc.perform(
                        get("/dashboard/admin")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                tokenProvider.getAdminToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.availableAssets")
                        .exists())

                .andExpect(jsonPath("$.assignedAssets")
                        .exists())

                .andExpect(jsonPath("$.damagedAssets")
                        .exists())

                .andExpect(jsonPath("$.underRepairAssets")
                        .exists());
    }

    @Test
    void shouldReturnRequestStatistics() throws Exception {

        mockMvc.perform(
                        get("/dashboard/admin")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                tokenProvider.getAdminToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.pendingManagerRequests")
                        .exists())

                .andExpect(jsonPath("$.pendingAdminRequests")
                        .exists());
    }
}