package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.builder.RepairRequestBuilder;
import org.app.itassetmanagementsystem.builder.ReplacementRequestBuilder;
import org.app.itassetmanagementsystem.builder.ReturnRequestBuilder;
import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.dto.request.*;
import org.app.itassetmanagementsystem.enums.*;
import org.app.itassetmanagementsystem.exception.InvalidRequestStateException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.builder.NewAssetRequestBuilder;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class WorkflowIntegrationTest extends BaseIntegrationTest {

    private Employee admin;
    private Employee manager;
    private Employee employee;

    @BeforeEach
    void setup() {

        admin = testDataFactory.createAdmin();

        manager = testDataFactory.createManager(admin);

        employee = testDataFactory.createEmployee(manager);
    }
    @Test
    void shouldCompleteNewAssetWorkflow() throws Exception {

        Asset asset = testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())

                        .contentType(MediaType.APPLICATION_JSON)

                        .content(toJson(request)))

                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository
                        .findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        assertEquals(
                RequestStatus.PENDING_MANAGER,
                savedRequest.getStatus());

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments(
                "Looks good.");

        mockMvc.perform(

                        put("/managers/{managerId}/requests/{requestId}/approve",

                                manager.getEmployeeId(),
                                savedRequest.getRequestId())

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER + testTokenProvider.getManagerToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(decision)))

                .andExpect(status().isOk());

        savedRequest =
                requestRepository
                        .findById(savedRequest.getRequestId())
                        .orElseThrow();

        assertEquals(
                RequestStatus.PENDING_ADMIN,
                savedRequest.getStatus());

        AssignAssetRequestDTO assignRequest =
                new AssignAssetRequestDTO();

        assignRequest.setRequestId(
                savedRequest.getRequestId());

        assignRequest.setEmployeeId(
                employee.getEmployeeId());

        assignRequest.setAssetId(
                asset.getId());

        assignRequest.setAssignedBy(
                "System Admin");

        assignRequest.setComments(
                "Assigned successfully.");

        assignRequest.setExpectedReturnDate(
                LocalDate.now().plusYears(3));

        mockMvc.perform(

                        post("/admin/assign-asset")

                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER + testTokenProvider.getAdminToken())

                                .contentType(MediaType.APPLICATION_JSON)

                                .content(toJson(assignRequest)))

                .andExpect(status().isCreated());

        Request completedRequest =
                requestRepository
                        .findById(savedRequest.getRequestId())
                        .orElseThrow();

        Asset assignedAsset =
                assetRepository
                        .findById(asset.getId())
                        .orElseThrow();

        AssetAssignment assignment =
                assignmentRepository
                        .findByEmployeeEmployeeIdAndStatus(
                                employee.getEmployeeId(),
                                AssignmentStatus.ACTIVE)
                        .orElseThrow();

        assertAll(

                () -> assertEquals(
                        RequestStatus.COMPLETED,
                        completedRequest.getStatus()),

                () -> assertEquals(
                        AssetStatus.ASSIGNED,
                        assignedAsset.getStatus()),

                () -> assertEquals(
                        AssignmentStatus.ACTIVE,
                        assignment.getStatus()),

                () -> assertEquals(
                        employee.getEmployeeId(),
                        assignment.getEmployee().getEmployeeId()),

                () -> assertEquals(
                        asset.getId(),
                        assignment.getAsset().getId()),

                () -> assertEquals(
                        completedRequest.getRequestId(),
                        assignment.getRequest().getRequestId()),

                () -> assertEquals(
                        "System Admin",
                        assignment.getAssignedBy()),

                () -> assertEquals(
                        "Assigned successfully.",
                        assignment.getComments()),

                () -> assertNotNull(
                        assignment.getAssignedDate()),

                () -> assertNotNull(
                        assignment.getExpectedReturnDate())

        );
    }
    @Test
    void shouldRejectAssignmentBeforeManagerApproval() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("System Admin");
        assign.setComments("Testing");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only requests pending admin action can be processed."));

        Request dbRequest =
                requestRepository.findById(savedRequest.getRequestId())
                        .orElseThrow();

        Asset dbAsset =
                assetRepository.findById(asset.getId())
                        .orElseThrow();

        assertAll(
                () -> assertEquals(
                        RequestStatus.PENDING_MANAGER,
                        dbRequest.getStatus()),

                () -> assertEquals(
                        AssetStatus.AVAILABLE,
                        dbAsset.getStatus()),

                () -> assertTrue(
                        assignmentRepository.findAll().isEmpty())
        );
    }
    @Test
    void shouldRejectWrongAssetCategory() throws Exception {

        Asset asset = testDataFactory.createAsset();

        asset.setCategory(AssetCategory.DESKTOP);

        assetRepository.save(asset);

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(put("/managers/{managerId}/requests/{requestId}/approve",
                        manager.getEmployeeId(),
                        savedRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getManagerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Testing");
        assign.setExpectedReturnDate(LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Selected asset does not belong to the requested category."));
    }
    @Test
    void shouldRejectAssignedAsset() throws Exception {

        Asset asset =
                testDataFactory.createAssignedAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(put("/managers/{managerId}/requests/{requestId}/approve",
                        manager.getEmployeeId(),
                        savedRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getManagerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Testing");
        assign.setExpectedReturnDate(LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Asset is not available for assignment."));
    }
    @Test
    void shouldRejectWrongEmployeeAssignment() throws Exception {

        Employee anotherEmployee =
                testDataFactory.createAnotherEmployee(manager);

        Asset asset =
                testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(anotherEmployee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Testing");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Request does not belong to the selected employee."));

        Request dbRequest =
                requestRepository.findById(savedRequest.getRequestId())
                        .orElseThrow();

        Asset dbAsset =
                assetRepository.findById(asset.getId())
                        .orElseThrow();

        assertAll(
                () -> assertEquals(
                        RequestStatus.PENDING_ADMIN,
                        dbRequest.getStatus()),

                () -> assertEquals(
                        AssetStatus.AVAILABLE,
                        dbAsset.getStatus()),

                () -> assertTrue(
                        assignmentRepository.findAll().isEmpty())
        );
    }

    @Test
    void shouldCompleteRepairWorkflow() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset();

        RepairRequestDTO repairRequest =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        // ==========================================================
        // Raise Repair Request
        // ==========================================================

        mockMvc.perform(post("/requests/repair")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(repairRequest)))
                .andExpect(status().isCreated());

        Request request =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        // ==========================================================
        // Manager Approval
        // ==========================================================

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Repair Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        // ==========================================================
        // Start Repair
        // ==========================================================

        mockMvc.perform(
                        put("/admin/repair/start/{requestId}",
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        Request inProgressRequest =
                requestRepository.findById(request.getRequestId())
                        .orElseThrow();

        Asset repairingAsset =
                assetRepository.findById(asset.getId())
                        .orElseThrow();

        assertAll(

                () -> assertEquals(
                        RequestStatus.IN_PROGRESS,
                        inProgressRequest.getStatus()),

                () -> assertEquals(
                        AssetStatus.UNDER_REPAIR,
                        repairingAsset.getStatus())

        );

        // ==========================================================
        // Complete Repair
        // ==========================================================

        mockMvc.perform(
                        put("/admin/repair/complete/{requestId}",
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        Request completedRequest =
                requestRepository.findById(request.getRequestId())
                        .orElseThrow();

        Asset completedAsset =
                assetRepository.findById(asset.getId())
                        .orElseThrow();

        assertAll(

                () -> assertEquals(
                        RequestStatus.COMPLETED,
                        completedRequest.getStatus()),

                () -> assertEquals(
                        AssetStatus.ASSIGNED,
                        completedAsset.getStatus())

        );
    }

    @Test
    void shouldRejectRepairStartBeforeManagerApproval() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset();

        RepairRequestDTO repairRequest =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(repairRequest)))
                .andExpect(status().isCreated());

        Request request =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        mockMvc.perform(
                        put("/admin/repair/start/{requestId}",
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only approved repair requests can be started."));
    }

    @Test
    void shouldRejectCompletingRepairBeforeStarting() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset();

        RepairRequestDTO repairRequest =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(repairRequest)))
                .andExpect(status().isCreated());

        Request request =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/admin/repair/complete/{requestId}",
                                request.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Repair must be IN_PROGRESS before it can be completed."));
    }

    @Test
    void shouldRejectNewAssetRequest() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Rejected due to insufficient justification.");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        Request dbRequest =
                requestRepository.findById(savedRequest.getRequestId())
                        .orElseThrow();

        assertAll(

                () -> assertEquals(
                        RequestStatus.REJECTED,
                        dbRequest.getStatus()),

                () -> assertEquals(
                        "Rejected due to insufficient justification.",
                        dbRequest.getManagerComments()),

                () -> assertNotNull(
                        dbRequest.getApprovedAt()),

                () -> assertEquals(
                        manager.getEmployeeId(),
                        dbRequest.getApprovedByManager().getEmployeeId())
        );
    }

    @Test
    void shouldNotAssignRejectedRequest() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Rejected");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Testing");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only requests pending admin action can be processed."));

        Request dbRequest =
                requestRepository.findById(savedRequest.getRequestId())
                        .orElseThrow();

        Asset dbAsset =
                assetRepository.findById(asset.getId())
                        .orElseThrow();

        assertAll(

                () -> assertEquals(
                        RequestStatus.REJECTED,
                        dbRequest.getStatus()),

                () -> assertEquals(
                        AssetStatus.AVAILABLE,
                        dbAsset.getStatus()),

                () -> assertTrue(
                        assignmentRepository.findAll().isEmpty())
        );
    }

    @Test
    void shouldNotRejectAlreadyRejectedRequest() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Rejected");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/reject",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only requests pending manager approval can be processed."));
    }

    @Test
    void shouldRejectAssigningCompletedRequest() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("First Assignment");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only requests pending admin action can be processed."));

        assertEquals(
                1,
                assignmentRepository.findAll().size());
    }


    @Test
    void shouldRejectAssignmentForInvalidRequest() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(99999L);
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Testing");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(1));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectAssignmentForInvalidEmployee() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(99999L);
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Testing");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectAssignmentForInvalidAsset() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(99999L);
        assign.setAssignedBy("Admin");
        assign.setComments("Testing");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectApprovingAlreadyApprovedRequest() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER +
                                        testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                savedRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER +
                                                testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only requests pending manager approval can be processed."));
    }
    @Test
    void shouldRejectApprovingRejectedRequest() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Rejected");

        mockMvc.perform(put("/managers/{managerId}/requests/{requestId}/reject",
                        manager.getEmployeeId(),
                        savedRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getManagerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(decision)))
                .andExpect(status().isOk());

        decision.setManagerComments("Trying Again");

        mockMvc.perform(put("/managers/{managerId}/requests/{requestId}/approve",
                        manager.getEmployeeId(),
                        savedRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getManagerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(decision)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only requests pending manager approval can be processed."));
    }

    @Test
    void shouldRejectRejectingApprovedRequest() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(put("/managers/{managerId}/requests/{requestId}/approve",
                        manager.getEmployeeId(),
                        savedRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getManagerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(decision)))
                .andExpect(status().isOk());

        decision.setManagerComments("Reject");

        mockMvc.perform(put("/managers/{managerId}/requests/{requestId}/reject",
                        manager.getEmployeeId(),
                        savedRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getManagerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(decision)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only requests pending manager approval can be processed."));
    }


    @Test
    void shouldRejectStartingRepairTwice() throws Exception {

        Asset asset =
                testDataFactory.createAssignedAsset();

        RepairRequestDTO repair =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(repair)))
                .andExpect(status().isCreated());

        Request repairRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                repairRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        mockMvc.perform(put("/admin/repair/start/{id}",
                        repairRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/admin/repair/start/{id}",
                        repairRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectCompletingRepairTwice() throws Exception {

        Asset asset =
                testDataFactory.createAssignedAsset();

        RepairRequestDTO repair =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(repair)))
                .andExpect(status().isCreated());

        Request repairRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                repairRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        mockMvc.perform(put("/admin/repair/start/{id}",
                        repairRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/admin/repair/complete/{id}",
                        repairRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/admin/repair/complete/{id}",
                        repairRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectApprovingReturnRequestTwice() throws Exception {

        Asset asset =
                testDataFactory.createAssignedAsset();

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/return")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request returnRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                returnRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/admin/return/{id}",
                                returnRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/admin/return/{id}",
                                returnRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only requests pending admin approval can be approved."));
    }


    ////////////
    @Test
    void shouldKeepAssignmentActiveAfterRepairCompletion() throws Exception {

        // ==========================================================
        // Create Available Asset
        // ==========================================================

        Asset asset =
                testDataFactory.createAsset();

        // ==========================================================
        // Raise New Asset Request
        // ==========================================================

        NewAssetRequestDTO newAssetRequest =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(newAssetRequest)))
                .andExpect(status().isCreated());

        Request newRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        // ==========================================================
        // Manager Approval
        // ==========================================================

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                newRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        // ==========================================================
        // Assign Asset
        // ==========================================================

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(newRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Initial Assignment");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isCreated());

        // ==========================================================
        // Raise Repair Request
        // ==========================================================

        RepairRequestDTO repairRequest =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(repairRequest)))
                .andExpect(status().isCreated());

        Request repairRequestEntity =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        decision.setManagerComments("Repair Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                repairRequestEntity.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/admin/repair/start/{requestId}",
                                repairRequestEntity.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/admin/repair/complete/{requestId}",
                                repairRequestEntity.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        // ==========================================================
        // Verify Assignment Still Active
        // ==========================================================

        AssetAssignment assignment =
                assignmentRepository
                        .findByAsset_IdAndStatus(
                                asset.getId(),
                                AssignmentStatus.ACTIVE)
                        .orElseThrow();

        Asset dbAsset =
                assetRepository.findById(asset.getId())
                        .orElseThrow();

        assertAll(

                () -> assertEquals(
                        AssignmentStatus.ACTIVE,
                        assignment.getStatus()),

                () -> assertNull(
                        assignment.getReturnedDate()),

                () -> assertEquals(
                        AssetStatus.ASSIGNED,
                        dbAsset.getStatus())

        );
    }

    @Test
    void shouldCreateAssignmentHistoryAfterAssignment() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(put("/managers/{managerId}/requests/{requestId}/approve",
                        manager.getEmployeeId(),
                        savedRequest.getRequestId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getManagerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(savedRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Assigned");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isCreated());

        List<AssetAssignment> assignments =
                assignmentRepository.findAll();

        assertEquals(1, assignments.size());

        AssetAssignment assignment =
                assignments.getFirst();

        assertAll(

                () -> assertEquals(
                        AssignmentStatus.ACTIVE,
                        assignment.getStatus()),

                () -> assertEquals(
                        employee.getEmployeeId(),
                        assignment.getEmployee().getEmployeeId()),

                () -> assertEquals(
                        asset.getId(),
                        assignment.getAsset().getId()),

                () -> assertEquals(
                        savedRequest.getRequestId(),
                        assignment.getRequest().getRequestId())

        );
    }

    @Test
    void shouldRejectReplacementWithAssignedReplacementAsset() throws Exception {

        // Current asset assigned to employee
        Asset currentAsset =
                testDataFactory.createAssignedAsset();

        ReplacementRequestDTO replacementRequest =
                ReplacementRequestBuilder.standard(
                        employee.getEmployeeId(),
                        currentAsset.getId());

        // Raise replacement request
        mockMvc.perform(post("/requests/replacement")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(replacementRequest)))
                .andExpect(status().isCreated());

        Request request =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        // Manager approval
        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                request.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        // Replacement asset already assigned
        Asset assignedReplacement =
                testDataFactory.createAssignedAsset();

        AssignReplacementRequestDTO dto =
                new AssignReplacementRequestDTO();

        dto.setReplacementAssetId(
                assignedReplacement.getId());

        dto.setAssignedBy("Admin");

        dto.setComments("Replacement");

        mockMvc.perform(
                        put("/admin/replacement/{requestId}",
                                request.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Asset is not available for assignment."));
    }
    @Test
    void shouldCreateReturnedAssignmentHistory() throws Exception {

        // ==========================================================
        // Create Available Asset
        // ==========================================================

        Asset asset =
                testDataFactory.createAsset();

        // ==========================================================
        // Raise New Asset Request
        // ==========================================================

        NewAssetRequestDTO newAssetRequest =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(newAssetRequest)))
                .andExpect(status().isCreated());

        Request newRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        // ==========================================================
        // Manager Approval
        // ==========================================================

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                newRequest.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        // ==========================================================
        // Assign Asset
        // ==========================================================

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(newRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Initial Assignment");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isCreated());

        // ==========================================================
        // Raise Return Request
        // ==========================================================

        ReturnRequestDTO returnRequest =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/return")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(returnRequest)))
                .andExpect(status().isCreated());

        Request returnRequestEntity =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        decision.setManagerComments("Return Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                returnRequestEntity.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        // ==========================================================
        // Admin Approval
        // ==========================================================

        mockMvc.perform(
                        put("/admin/return/{requestId}",
                                returnRequestEntity.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        // ==========================================================
        // Complete Return
        // ==========================================================

        mockMvc.perform(
                        put("/admin/return/complete/{requestId}",
                                returnRequestEntity.getRequestId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        // ==========================================================
        // Verify History
        // ==========================================================

        AssetAssignment assignment =
                assignmentRepository
                        .findByAsset_IdAndStatus(
                                asset.getId(),
                                AssignmentStatus.RETURNED)
                        .orElseThrow();

        Asset dbAsset =
                assetRepository.findById(asset.getId())
                        .orElseThrow();

        Request completedRequest =
                requestRepository.findById(
                                returnRequestEntity.getRequestId())
                        .orElseThrow();

        assertAll(

                () -> assertEquals(
                        AssignmentStatus.RETURNED,
                        assignment.getStatus()),

                () -> assertNotNull(
                        assignment.getReturnedDate()),

                () -> assertEquals(
                        AssetStatus.AVAILABLE,
                        dbAsset.getStatus()),

                () -> assertEquals(
                        RequestStatus.COMPLETED,
                        completedRequest.getStatus()),

                () -> assertEquals(
                        employee.getEmployeeId(),
                        assignment.getEmployee().getEmployeeId()),

                () -> assertEquals(
                        asset.getId(),
                        assignment.getAsset().getId())

        );
    }
    @Test
    void shouldRejectSecondActiveRequestForSameAsset() throws Exception {

        Asset asset =
                testDataFactory.createAssignedAsset();

        // ==========================================================
        // First Repair Request
        // ==========================================================

        RepairRequestDTO firstRequest =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(firstRequest)))
                .andExpect(status().isCreated());

        // ==========================================================
        // Second Repair Request
        // ==========================================================

        RepairRequestDTO secondRequest =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(secondRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("An active request already exists for this asset."));

        assertEquals(
                1,
                requestRepository.findAll().size());
    }
}