package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.builder.NewAssetRequestBuilder;
import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.dto.request.ManagerDecisionRequestDTO;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class ManagerIntegrationTest extends BaseIntegrationTest {

    private Employee admin;
    private Employee manager;
    private Employee employee;

    @BeforeEach
    void setup() {

        admin = testDataFactory.createAdmin();

        manager = testDataFactory.createManager(admin);

        employee = testDataFactory.createEmployee(manager);
    }

    // ==========================================================
    // Dashboard
    // ==========================================================

    @Test
    void shouldReturnManagerDashboard() throws Exception {

        mockMvc.perform(
                        get("/managers/{managerId}/dashboard",
                                manager.getEmployeeId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.managerId")
                        .value(manager.getEmployeeId()))

                .andExpect(jsonPath("$.managerName")
                        .value("Rahul Sharma"))

                .andExpect(jsonPath("$.totalTeamMembers")
                        .value(1))

                .andExpect(jsonPath("$.pendingApprovalCount")
                        .value(0));
    }

    @Test
    void shouldReturnEmptyPendingRequestsInitially() throws Exception {

        mockMvc.perform(
                        get("/managers/{managerId}/pending-requests",
                                manager.getEmployeeId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.length()")
                        .value(0));
    }

    @Test
    void shouldShowPendingRequestInDashboard() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        mockMvc.perform(
                        get("/managers/{managerId}/dashboard",
                                manager.getEmployeeId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.pendingApprovalCount")
                        .value(1))

                .andExpect(jsonPath("$.pendingRequests.length()")
                        .value(1))

                .andExpect(jsonPath("$.pendingRequests[0].requestId")
                        .value(request.getRequestId()));
    }

    // ==========================================================
    // Pending Requests
    // ==========================================================

    @Test
    void shouldReturnPendingRequests() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        mockMvc.perform(
                        get("/managers/{managerId}/pending-requests",
                                manager.getEmployeeId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$[0].requestId")
                        .value(request.getRequestId()))

                .andExpect(jsonPath("$[0].employeeId")
                        .value(employee.getEmployeeId()))

                .andExpect(jsonPath("$[0].employeeCode")
                        .value(employee.getEmployeeCode()));
    }

    @Test
    void shouldApprovePendingRequest() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(
                manager,
                request);

        Request updated =
                requestRepository
                        .findById(request.getRequestId())
                        .orElseThrow();

        assertEquals(
                RequestStatus.PENDING_ADMIN,
                updated.getStatus());
    }

    @Test
    void shouldRejectPendingRequest() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.rejectRequest(
                manager,
                request);

        Request updated =
                requestRepository
                        .findById(request.getRequestId())
                        .orElseThrow();

        assertEquals(
                RequestStatus.REJECTED,
                updated.getStatus());
    }

    // ==========================================================
    // Validation
    // ==========================================================

    @Test
    void shouldRejectApproveRequestOutsideManagersOwnership() throws Exception {

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                99999L)

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.message")
                        .value("Request 99999 does not belong to this manager."));
    }

    @Test
    void shouldRejectRejectRequestOutsideManagersOwnership() throws Exception {

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Rejected");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                99999L)

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isForbidden())

                .andExpect(jsonPath("$.message")
                        .value("Request 99999 does not belong to this manager."));
    }

    @Test
    void shouldRejectApproveAlreadyApprovedRequest() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(
                manager,
                request);

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Again");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectRejectAlreadyRejectedRequest() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.rejectRequest(
                manager,
                request);

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Again");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectApproveWithInvalidManagerId() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                99999L,
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDashboardForInvalidManager() throws Exception {

        mockMvc.perform(
                        get("/managers/{managerId}/dashboard",
                                99999L)

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isNotFound());
    }

    // ==========================================================
// Manager Ownership
// ==========================================================

    @Test
    void shouldNotSeeOtherManagersPendingRequests() throws Exception {

        Employee anotherManager =
                testDataFactory.createAnotherManager();

        Employee anotherEmployee =
                testDataFactory.createAnotherEmployee(
                        anotherManager);

        integrationHelper.raiseNewAssetRequest(
                NewAssetRequestBuilder.standard(
                        anotherEmployee.getEmployeeId()));

        mockMvc.perform(
                        get("/managers/{managerId}/pending-requests",
                                manager.getEmployeeId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.length()")
                        .value(0));
    }

    @Test
    void shouldRejectApprovingAnotherManagersRequest() throws Exception {

        Employee anotherManager =
                testDataFactory.createAnotherManager();

        Employee anotherEmployee =
                testDataFactory.createAnotherEmployee(
                        anotherManager);

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                anotherEmployee.getEmployeeId()));

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectRejectingAnotherManagersRequest() throws Exception {

        Employee anotherManager =
                testDataFactory.createAnotherManager();

        Employee anotherEmployee =
                testDataFactory.createAnotherEmployee(
                        anotherManager);

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                anotherEmployee.getEmployeeId()));

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Rejected");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isForbidden());
    }

//
// ==========================================================
// Dashboard Accuracy
// ==========================================================
//

    @Test
    void shouldShowTwoPendingRequests() throws Exception {

        integrationHelper.raiseNewAssetRequest(
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId()));

        integrationHelper.raiseNewAssetRequest(
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId()));

        mockMvc.perform(
                        get("/managers/{managerId}/dashboard",
                                manager.getEmployeeId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.pendingApprovalCount")
                        .value(2));
    }

    @Test
    void shouldDecreasePendingCountAfterApproval() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(
                manager,
                request);

        mockMvc.perform(
                        get("/managers/{managerId}/dashboard",
                                manager.getEmployeeId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.pendingApprovalCount")
                        .value(0));
    }

    @Test
    void shouldDecreasePendingCountAfterRejection() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.rejectRequest(
                manager,
                request);

        mockMvc.perform(
                        get("/managers/{managerId}/dashboard",
                                manager.getEmployeeId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.pendingApprovalCount")
                        .value(0));
    }

//
// ==========================================================
// Comments
// ==========================================================
//

    @Test
    void shouldSaveApprovalComment() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments(
                "Approved after verification.");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isOk());

        Request updated =
                requestRepository.findById(
                                request.getRequestId())
                        .orElseThrow();

        assertEquals(
                "Approved after verification.",
                updated.getManagerComments());
    }

    @Test
    void shouldSaveRejectComment() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments(
                "Insufficient justification.");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                request.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isOk());

        Request updated =
                requestRepository.findById(
                                request.getRequestId())
                        .orElseThrow();

        assertEquals(
                "Insufficient justification.",
                updated.getManagerComments());
    }

//
// ==========================================================
// Authorization
// ==========================================================
//

    @Test
    void shouldRejectDashboardWithoutToken() throws Exception {

        mockMvc.perform(
                        get("/managers/{managerId}/dashboard",
                                manager.getEmployeeId()))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectPendingRequestsWithoutToken() throws Exception {

        mockMvc.perform(
                        get("/managers/{managerId}/pending-requests",
                                manager.getEmployeeId()))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectApproveWithoutToken() throws Exception {

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                1L)

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectRejectWithoutToken() throws Exception {

        ManagerDecisionRequestDTO dto =
                new ManagerDecisionRequestDTO();

        dto.setManagerComments("Rejected");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                1L)

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(dto)))

                .andExpect(status().isForbidden());
    }

}