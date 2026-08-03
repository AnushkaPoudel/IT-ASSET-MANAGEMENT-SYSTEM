package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.builder.AssetBuilder;
import org.app.itassetmanagementsystem.builder.NewAssetRequestBuilder;
import org.app.itassetmanagementsystem.builder.RepairRequestBuilder;
import org.app.itassetmanagementsystem.builder.ReplacementRequestBuilder;
import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.AssignReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ManagerDecisionRequestDTO;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AdminIntegrationTest extends BaseIntegrationTest {

    private Employee admin;
    private Employee manager;
    private Employee employee;

    @BeforeEach
    void setup() {

        admin = testDataFactory.createAdmin();

        manager = testDataFactory.createManager(admin);

        employee = testDataFactory.createEmployee(manager);
    }

    // Paste all tests below this line
    // ==========================================================
// Pending Requests
// ==========================================================

    @Test
    void shouldReturnEmptyPendingAdminRequests() throws Exception {

        mockMvc.perform(
                        get("/admin/pending-requests")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnPendingAdminRequests() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(
                manager,
                request);

        mockMvc.perform(
                        get("/admin/pending-requests")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].requestId")
                        .value(request.getRequestId()));
    }

//
// ==========================================================
// Active Assignments
// ==========================================================
//

    @Test
    void shouldReturnNoActiveAssignmentsInitially() throws Exception {

        mockMvc.perform(
                        get("/admin/active-assignments")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnActiveAssignments1() throws Exception {

        integrationHelper.completeNewAssetWorkflow(
                employee);

        mockMvc.perform(
                        get("/admin/active-assignments")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturnNoActiveAssignmentsAfterReturn() throws Exception {

        Request request =
                integrationHelper.raiseReturnRequest(employee);

        integrationHelper.approveRequest(
                manager,
                request);

        integrationHelper.approveReturn(request);

        integrationHelper.completeReturn(request);

        mockMvc.perform(
                        get("/admin/active-assignments")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

//
// ==========================================================
// Warranty Report
// ==========================================================
//

    @Test
    void shouldReturnWarrantyReport() throws Exception {

        testDataFactory.createAsset();

        mockMvc.perform(
                        get("/admin/reports/warranty")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

//
// ==========================================================
// Damaged Assets
// ==========================================================
//

    @Test
    void shouldReturnNoDamagedAssets() throws Exception {

        mockMvc.perform(
                        get("/admin/reports/damaged")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnDamagedAssets() throws Exception {

        testDataFactory.createDamagedAsset();

        mockMvc.perform(
                        get("/admin/reports/damaged")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

//
// ==========================================================
// Authorization
// ==========================================================
//

    @Test
    void shouldRejectPendingRequestsWithoutToken() throws Exception {

        mockMvc.perform(
                        get("/admin/pending-requests"))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectActiveAssignmentsWithoutToken() throws Exception {

        mockMvc.perform(
                        get("/admin/active-assignments"))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectWarrantyReportWithoutToken() throws Exception {

        mockMvc.perform(
                        get("/admin/reports/warranty"))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectDamagedReportWithoutToken() throws Exception {

        mockMvc.perform(
                        get("/admin/reports/damaged"))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectAssignAssetWithoutToken() throws Exception {

        AssignAssetRequestDTO dto =
                new AssignAssetRequestDTO();

        mockMvc.perform(
                        post("/admin/assign-asset")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(dto)))

                .andExpect(status().isForbidden());
    }

    // ==========================================================
// Assign Asset
// ==========================================================

    @Test
    void shouldAssignAssetSuccessfully() throws Exception {

        Asset asset = testDataFactory.createAsset();

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(manager, request);

        AssignAssetRequestDTO dto =
                new AssignAssetRequestDTO();

        dto.setRequestId(request.getRequestId());
        dto.setEmployeeId(employee.getEmployeeId());
        dto.setAssetId(asset.getId());
        dto.setAssignedBy("Admin");
        dto.setComments("Assigned");
        dto.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(
                        post("/admin/assign-asset")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(dto)))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status")
                        .value("ACTIVE"));
    }

    @Test
    void shouldRejectAssignAssetForUnknownRequest() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        AssignAssetRequestDTO dto =
                new AssignAssetRequestDTO();

        dto.setRequestId(99999L);
        dto.setEmployeeId(employee.getEmployeeId());
        dto.setAssetId(asset.getId());
        dto.setAssignedBy("Admin");
        dto.setComments("Assigned");
        dto.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(
                        post("/admin/assign-asset")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(dto)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectAssignAssetForUnknownEmployee() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(
                manager,
                request);

        AssignAssetRequestDTO dto =
                new AssignAssetRequestDTO();

        dto.setRequestId(request.getRequestId());
        dto.setEmployeeId(99999L);
        dto.setAssetId(asset.getId());
        dto.setAssignedBy("Admin");
        dto.setComments("Assigned");
        dto.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(
                        post("/admin/assign-asset")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(dto)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectAssignAssetForUnknownAsset() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(
                manager,
                request);

        AssignAssetRequestDTO dto =
                new AssignAssetRequestDTO();

        dto.setRequestId(request.getRequestId());
        dto.setEmployeeId(employee.getEmployeeId());
        dto.setAssetId(99999L);
        dto.setAssignedBy("Admin");
        dto.setComments("Assigned");
        dto.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(
                        post("/admin/assign-asset")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(dto)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectAssignAssetWithoutManagerApproval() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        AssignAssetRequestDTO dto =
                new AssignAssetRequestDTO();

        dto.setRequestId(request.getRequestId());
        dto.setEmployeeId(employee.getEmployeeId());
        dto.setAssetId(asset.getId());
        dto.setAssignedBy("Admin");
        dto.setComments("Assigned");
        dto.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(
                        post("/admin/assign-asset")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(dto)))

                .andExpect(status().isBadRequest());
    }

//
// ==========================================================
// Return Approval
// ==========================================================
//

    @Test
    void shouldApproveReturnRequest() throws Exception {

        Request request =
                integrationHelper.raiseReturnRequest(employee);

        integrationHelper.approveRequest(
                manager,
                request);

        mockMvc.perform(
                        put("/admin/return/{id}",
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("APPROVED"));
    }

    @Test
    void shouldRejectApproveReturnForUnknownRequest() throws Exception {

        mockMvc.perform(
                        put("/admin/return/99999")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectApprovingReturnTwice() throws Exception {

        Request request =
                integrationHelper.raiseReturnRequest(employee);

        integrationHelper.approveRequest(
                manager,
                request);

        mockMvc.perform(
                        put("/admin/return/{id}",
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/admin/return/{id}",
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isBadRequest());
    }

//
// ==========================================================
// Authorization
// ==========================================================
//

    @Test
    void shouldRejectAssignAssetWithoutAuthentication() throws Exception {

        AssignAssetRequestDTO dto =
                new AssignAssetRequestDTO();

        mockMvc.perform(
                        post("/admin/assign-asset")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(dto)))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectReturnApprovalWithoutAuthentication() throws Exception {

        mockMvc.perform(
                        put("/admin/return/1"))

                .andExpect(status().isForbidden());
    }

    // ==========================================================
// Replacement Workflow
// ==========================================================

    @Test
    void shouldReplaceAssetSuccessfully() throws Exception {

        Asset oldAsset = testDataFactory.createAsset();

        Request newRequest =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(manager, newRequest);

        integrationHelper.assignAsset(
                newRequest,
                employee,
                oldAsset.getId());

        Asset replacementAsset =
                AssetBuilder.standardLaptop();

        replacementAsset.setAssetCode("AST_REPLACE_001");
        replacementAsset.setSerialNumber("SERIAL_REPLACE_001");

        replacementAsset =
                assetRepository.save(replacementAsset);

        Request replacementRequest =
                integrationHelper.raiseReplacementRequest(
                        ReplacementRequestBuilder.standard(
                                employee.getEmployeeId(),
                                oldAsset.getId()));

        integrationHelper.approveRequest(
                manager,
                replacementRequest);

        AssignReplacementRequestDTO dto =
                new AssignReplacementRequestDTO();

        dto.setReplacementAssetId(
                replacementAsset.getId());

        dto.setAssignedBy("Admin");

        dto.setComments("Replacement Approved");

        mockMvc.perform(
                        put("/admin/replacement/{requestId}",
                                replacementRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(json())
                                .content(toJson(dto)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetId")
                        .value(replacementAsset.getId()))
                .andExpect(jsonPath("$.status")
                        .value("ACTIVE"));
    }

    @Test
    void shouldRejectReplacementWithUnknownAsset() throws Exception {

        Asset oldAsset =
                testDataFactory.createAssignedAsset(employee);

        Request replacementRequest =
                integrationHelper.raiseReplacementRequest(
                        ReplacementRequestBuilder.standard(
                                employee.getEmployeeId(),
                                oldAsset.getId()));

        integrationHelper.approveRequest(
                manager,
                replacementRequest);

        AssignReplacementRequestDTO dto =
                new AssignReplacementRequestDTO();

        dto.setReplacementAssetId(99999L);
        dto.setAssignedBy("Admin");
        dto.setComments("Replacement");

        mockMvc.perform(
                        put("/admin/replacement/{requestId}",
                                replacementRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(json())
                                .content(toJson(dto)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectReplacementWithSameAsset() throws Exception {

        Asset assigned =
                testDataFactory.createAssignedAsset(employee);

        Request replacementRequest =
                integrationHelper.raiseReplacementRequest(
                        ReplacementRequestBuilder.standard(
                                employee.getEmployeeId(),
                                assigned.getId()));

        integrationHelper.approveRequest(
                manager,
                replacementRequest);

        AssignReplacementRequestDTO dto =
                new AssignReplacementRequestDTO();

        dto.setReplacementAssetId(
                assigned.getId());

        dto.setAssignedBy("Admin");
        dto.setComments("Replacement");

        mockMvc.perform(
                        put("/admin/replacement/{requestId}",
                                replacementRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(json())
                                .content(toJson(dto)))

                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectReplacementForUnknownRequest() throws Exception {

        Asset replacement =
                testDataFactory.createAsset();

        AssignReplacementRequestDTO dto =
                new AssignReplacementRequestDTO();

        dto.setReplacementAssetId(
                replacement.getId());

        dto.setAssignedBy("Admin");
        dto.setComments("Replacement");

        mockMvc.perform(
                        put("/admin/replacement/99999")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(json())
                                .content(toJson(dto)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectReplacementWithoutManagerApproval() throws Exception {

        Asset assigned =
                testDataFactory.createAssignedAsset(employee);

        Asset replacement =
                testDataFactory.createAsset();

        Request replacementRequest =
                integrationHelper.raiseReplacementRequest(
                        ReplacementRequestBuilder.standard(
                                employee.getEmployeeId(),
                                assigned.getId()));

        AssignReplacementRequestDTO dto =
                new AssignReplacementRequestDTO();

        dto.setReplacementAssetId(
                replacement.getId());

        dto.setAssignedBy("Admin");

        dto.setComments("Replacement");

        mockMvc.perform(
                        put("/admin/replacement/{requestId}",
                                replacementRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(json())
                                .content(toJson(dto)))

                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectReplacementWithoutAuthentication() throws Exception {

        AssignReplacementRequestDTO dto =
                new AssignReplacementRequestDTO();

        dto.setReplacementAssetId(1L);

        dto.setAssignedBy("Admin");

        dto.setComments("Replacement");

        mockMvc.perform(
                        put("/admin/replacement/1")
                                .contentType(json())
                                .content(toJson(dto)))

                .andExpect(status().isForbidden());
    }

    // ==========================================================
// Repair Workflow
// ==========================================================

    @Test
    void shouldStartRepairSuccessfully() throws Exception {

        AssetAssignment assignment =
                integrationHelper.completeNewAssetWorkflow(employee);

        Request repairRequest =
                integrationHelper.raiseRepairRequest(
                        RepairRequestBuilder.standard(
                                employee.getEmployeeId(),
                                assignment.getAsset().getId()));

        integrationHelper.approveRequest(
                manager,
                repairRequest);

        mockMvc.perform(
                        put("/admin/repair/start/{requestId}",
                                repairRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("UNDER_REPAIR"));
    }

    @Test
    void shouldCompleteRepairSuccessfully() throws Exception {

        AssetAssignment assignment =
                integrationHelper.completeNewAssetWorkflow(employee);

        Request repairRequest =
                integrationHelper.raiseRepairRequest(
                        RepairRequestBuilder.standard(
                                employee.getEmployeeId(),
                                assignment.getAsset().getId()));

        integrationHelper.approveRequest(
                manager,
                repairRequest);

        integrationHelper.startRepair(repairRequest);

        mockMvc.perform(
                        put("/admin/repair/complete/{requestId}",
                                repairRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("ASSIGNED"));

        Asset repairedAsset =
                assetRepository.findById(
                                assignment.getAsset().getId())
                        .orElseThrow();

        assertEquals(
                AssetStatus.ASSIGNED,
                repairedAsset.getStatus());
    }

    @Test
    void shouldRejectCompletingRepairBeforeStarting() throws Exception {

        AssetAssignment assignment =
                integrationHelper.completeNewAssetWorkflow(employee);

        Request repairRequest =
                integrationHelper.raiseRepairRequest(
                        RepairRequestBuilder.standard(
                                employee.getEmployeeId(),
                                assignment.getAsset().getId()));

        integrationHelper.approveRequest(
                manager,
                repairRequest);

        mockMvc.perform(
                        put("/admin/repair/complete/{requestId}",
                                repairRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectStartingRepairTwice() throws Exception {

        AssetAssignment assignment =
                integrationHelper.completeNewAssetWorkflow(employee);

        Request repairRequest =
                integrationHelper.raiseRepairRequest(
                        RepairRequestBuilder.standard(
                                employee.getEmployeeId(),
                                assignment.getAsset().getId()));

        integrationHelper.approveRequest(
                manager,
                repairRequest);

        integrationHelper.startRepair(repairRequest);

        mockMvc.perform(
                        put("/admin/repair/start/{requestId}",
                                repairRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectCompletingRepairTwice() throws Exception {

        AssetAssignment assignment =
                integrationHelper.completeNewAssetWorkflow(employee);

        Request repairRequest =
                integrationHelper.raiseRepairRequest(
                        RepairRequestBuilder.standard(
                                employee.getEmployeeId(),
                                assignment.getAsset().getId()));

        integrationHelper.approveRequest(
                manager,
                repairRequest);

        integrationHelper.startRepair(repairRequest);

        integrationHelper.completeRepair(repairRequest);

        mockMvc.perform(
                        put("/admin/repair/complete/{requestId}",
                                repairRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectRepairForUnknownRequest() throws Exception {

        mockMvc.perform(
                        put("/admin/repair/start/99999")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectRepairCompletionForUnknownRequest() throws Exception {

        mockMvc.perform(
                        put("/admin/repair/complete/99999")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectStartingRepairWithoutAuthentication() throws Exception {

        mockMvc.perform(
                        put("/admin/repair/start/1"))

                .andExpect(status().isForbidden());
    }

    // ==========================================================
// Return Workflow Edge Cases
// ==========================================================

    @Test
    void shouldRejectCompletingReturnBeforeApproval() throws Exception {

        Request request =
                integrationHelper.raiseReturnRequest(employee);

        integrationHelper.approveRequest(
                manager,
                request);

        mockMvc.perform(
                        put("/admin/return/complete/{id}",
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectCompletingUnknownReturnRequest() throws Exception {

        mockMvc.perform(
                        put("/admin/return/complete/99999")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectApprovingUnknownReturnRequest() throws Exception {

        mockMvc.perform(
                        put("/admin/return/99999")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectReturnCompletionWithoutAuthentication() throws Exception {

        mockMvc.perform(
                        put("/admin/return/complete/1"))

                .andExpect(status().isForbidden());
    }

// ==========================================================
// Authorization
// ==========================================================

    @Test
    void shouldRejectEmployeeAccessingPendingRequests() throws Exception {

        mockMvc.perform(
                        get("/admin/pending-requests")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getEmployeeToken()))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectManagerAccessingPendingRequests() throws Exception {

        mockMvc.perform(
                        get("/admin/pending-requests")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken()))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectEmployeeAccessingWarrantyReport() throws Exception {

        mockMvc.perform(
                        get("/admin/reports/warranty")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getEmployeeToken()))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectEmployeeAccessingDamagedReport() throws Exception {

        mockMvc.perform(
                        get("/admin/reports/damaged")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getEmployeeToken()))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectEmployeeAccessingActiveAssignments() throws Exception {

        mockMvc.perform(
                        get("/admin/active-assignments")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getEmployeeToken()))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectAdminEndpointsWithoutToken() throws Exception {

        mockMvc.perform(
                        get("/admin/pending-requests"))

                .andExpect(status().isForbidden());
    }

    // ==========================================================
// Reports
// ==========================================================

    @Test
    void shouldReturnEmptyPendingRequests() throws Exception {

        mockMvc.perform(
                        get("/admin/pending-requests")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnPendingAdminRequests1() throws Exception {

        Request request =
                integrationHelper.raiseNewAssetRequest(
                        NewAssetRequestBuilder.standard(
                                employee.getEmployeeId()));

        integrationHelper.approveRequest(
                manager,
                request);

        mockMvc.perform(
                        get("/admin/pending-requests")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].requestId")
                        .value(request.getRequestId()));
    }

    @Test
    void shouldReturnWarrantyReport1() throws Exception {

        testDataFactory.createAsset();

        mockMvc.perform(
                        get("/admin/reports/warranty")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturnDamagedAssetsReport() throws Exception {

        testDataFactory.createDamagedAsset();

        mockMvc.perform(
                        get("/admin/reports/damaged")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturnActiveAssignments() throws Exception {

        integrationHelper.completeNewAssetWorkflow(employee);

        mockMvc.perform(
                        get("/admin/active-assignments")
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

}