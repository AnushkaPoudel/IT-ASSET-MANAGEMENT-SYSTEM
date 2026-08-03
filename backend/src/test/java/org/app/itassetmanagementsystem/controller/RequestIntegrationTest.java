package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.builder.NewAssetRequestBuilder;
import org.app.itassetmanagementsystem.builder.RepairRequestBuilder;
import org.app.itassetmanagementsystem.builder.ReplacementRequestBuilder;
import org.app.itassetmanagementsystem.builder.ReturnRequestBuilder;
import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.dto.request.NewAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;
public class RequestIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private AssetAssignmentRepository assignmentRepository;

    private String employeeToken;

    private Employee admin;
    private Employee manager;
    private Employee employee;

    @BeforeEach
    void setupData() {

        admin = testDataFactory.createAdmin();

        manager = testDataFactory.createManager(admin);

        employee = testDataFactory.createEmployee(manager);

        employeeToken =
                testTokenProvider.getEmployeeToken();
    }

    // ==========================================================
    // NEW ASSET REQUEST
    // ==========================================================

    @Test
    void shouldRaiseNewAssetRequest() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.requestId").exists())

                .andExpect(jsonPath("$.employeeId")
                        .value(employee.getEmployeeId()))

                .andExpect(jsonPath("$.employeeCode")
                        .value(TestConstants.EMPLOYEE_CODE))

                .andExpect(jsonPath("$.employeeName")
                        .value(
                                TestConstants.EMPLOYEE_FIRST_NAME +
                                        " " +
                                        TestConstants.EMPLOYEE_LAST_NAME))

                .andExpect(jsonPath("$.requestType")
                        .value("NEW_ASSET"))

                .andExpect(jsonPath("$.status")
                        .value("PENDING_MANAGER"))

                .andExpect(jsonPath("$.requestedCategory")
                        .value("LAPTOP"))

                .andExpect(jsonPath("$.priority")
                        .value("MEDIUM"))

                .andExpect(jsonPath("$.reason")
                        .value(TestConstants.NEW_ASSET_REASON))

                .andExpect(jsonPath("$.createdAt").exists())

                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void shouldPersistNewAssetRequest() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isCreated());

        Request savedRequest =
                requestRepository
                        .findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        org.junit.jupiter.api.Assertions.assertAll(

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        employee.getEmployeeId(),
                        savedRequest.getEmployee().getEmployeeId()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        RequestType.NEW_ASSET,
                        savedRequest.getRequestType()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        RequestStatus.PENDING_MANAGER,
                        savedRequest.getStatus()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        TestConstants.NEW_ASSET_REASON,
                        savedRequest.getReason()),

                () -> org.junit.jupiter.api.Assertions.assertNotNull(
                        savedRequest.getCreatedAt()),

                () -> org.junit.jupiter.api.Assertions.assertNotNull(
                        savedRequest.getUpdatedAt())
        );
    }

    @Test
    void shouldRejectUnknownEmployee() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(99999L);

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isNotFound());
    }
    // ==========================================================
    // VALIDATION
    // ==========================================================

    @Test
    void shouldRejectMissingEmployeeId() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        request.setEmployeeId(null);

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.message")
                        .value("Validation Failed"))

                .andExpect(jsonPath("$.errors.employeeId")
                        .exists());
    }

    @Test
    void shouldRejectMissingRequestedCategory() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        request.setRequestedCategory(null);

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errors.requestedCategory")
                        .exists());
    }

    @Test
    void shouldRejectMissingPriority() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        request.setPriority(null);

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errors.priority")
                        .exists());
    }

    @Test
    void shouldRejectBlankReason() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        request.setReason("");

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errors.reason")
                        .exists());
    }

    // ==========================================================
    // SECURITY
    // ==========================================================

    @Test
    void shouldRejectNewAssetRequestWithoutJwt() throws Exception {

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isForbidden());
    }
    // ==========================================================
    // RETURN REQUEST
    // ==========================================================

    @Test
    void shouldRaiseReturnRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/return")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.requestId").exists())

                .andExpect(jsonPath("$.employeeId")
                        .value(employee.getEmployeeId()))

                .andExpect(jsonPath("$.assetId")
                        .value(asset.getId()))

                .andExpect(jsonPath("$.assetCode")
                        .value(asset.getAssetCode()))

                .andExpect(jsonPath("$.assetName")
                        .value(asset.getAssetName()))

                .andExpect(jsonPath("$.requestType")
                        .value("RETURN"))

                .andExpect(jsonPath("$.status")
                        .value("PENDING_MANAGER"))

                .andExpect(jsonPath("$.reason")
                        .value(TestConstants.RETURN_REASON));
    }

    @Test
    void shouldPersistReturnRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/return")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isCreated());

        Request saved =
                requestRepository
                        .findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        org.junit.jupiter.api.Assertions.assertAll(

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        RequestType.RETURN,
                        saved.getRequestType()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        RequestStatus.PENDING_MANAGER,
                        saved.getStatus()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        employee.getEmployeeId(),
                        saved.getEmployee().getEmployeeId()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        asset.getId(),
                        saved.getAsset().getId()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        TestConstants.RETURN_REASON,
                        saved.getReason()),

                () -> org.junit.jupiter.api.Assertions.assertNotNull(
                        saved.getCreatedAt()),

                () -> org.junit.jupiter.api.Assertions.assertNotNull(
                        saved.getUpdatedAt())
        );
    }

    @Test
    void shouldRejectUnknownEmployeeForReturnRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        99999L,
                        asset.getId());

        mockMvc.perform(post("/requests/return")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectUnknownAssetForReturnRequest() throws Exception {

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        99999L);

        mockMvc.perform(post("/requests/return")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectMissingAssetIdForReturnRequest() throws Exception {

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        1L);

        request.setAssetId(null);

        mockMvc.perform(post("/requests/return")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errors.assetId")
                        .exists());
    }

    @Test
    void shouldRejectBlankReasonForReturnRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        request.setReason("");

        mockMvc.perform(post("/requests/return")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errors.reason")
                        .exists());
    }
    // ==========================================================
    // REPAIR REQUEST
    // ==========================================================

    @Test
    void shouldRaiseRepairRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        RepairRequestDTO request =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.requestId").exists())

                .andExpect(jsonPath("$.employeeId")
                        .value(employee.getEmployeeId()))

                .andExpect(jsonPath("$.assetId")
                        .value(asset.getId()))

                .andExpect(jsonPath("$.requestType")
                        .value("REPAIR"))

                .andExpect(jsonPath("$.status")
                        .value("PENDING_MANAGER"))

                .andExpect(jsonPath("$.priority")
                        .value("HIGH"))

                .andExpect(jsonPath("$.reason")
                        .value(TestConstants.REPAIR_REASON));
    }

    @Test
    void shouldPersistRepairRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        RepairRequestDTO request =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isCreated());

        Request saved =
                requestRepository
                        .findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        org.junit.jupiter.api.Assertions.assertAll(

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        RequestType.REPAIR,
                        saved.getRequestType()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        RequestStatus.PENDING_MANAGER,
                        saved.getStatus()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        employee.getEmployeeId(),
                        saved.getEmployee().getEmployeeId()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        asset.getId(),
                        saved.getAsset().getId()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        TestConstants.REPAIR_REASON,
                        saved.getReason()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        saved.getPriority().name(),
                        "HIGH")
        );
    }

    @Test
    void shouldRejectMissingPriorityForRepairRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        RepairRequestDTO request =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        request.setPriority(null);

        mockMvc.perform(post("/requests/repair")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errors.priority")
                        .exists());
    }

    @Test
    void shouldRejectUnknownAssetForRepairRequest() throws Exception {

        RepairRequestDTO request =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        99999L);

        mockMvc.perform(post("/requests/repair")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isNotFound());
    }

    // ==========================================================
    // REPLACEMENT REQUEST
    // ==========================================================

    @Test
    void shouldRaiseReplacementRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReplacementRequestDTO request =
                ReplacementRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/replacement")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.requestId").exists())

                .andExpect(jsonPath("$.employeeId")
                        .value(employee.getEmployeeId()))

                .andExpect(jsonPath("$.assetId")
                        .value(asset.getId()))

                .andExpect(jsonPath("$.requestType")
                        .value("REPLACEMENT"))

                .andExpect(jsonPath("$.status")
                        .value("PENDING_MANAGER"))

                .andExpect(jsonPath("$.priority")
                        .value("HIGH"))

                .andExpect(jsonPath("$.reason")
                        .value(TestConstants.REPLACEMENT_REASON));
    }

    @Test
    void shouldPersistReplacementRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReplacementRequestDTO request =
                ReplacementRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/replacement")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isCreated());

        Request saved =
                requestRepository
                        .findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        org.junit.jupiter.api.Assertions.assertAll(

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        RequestType.REPLACEMENT,
                        saved.getRequestType()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        RequestStatus.PENDING_MANAGER,
                        saved.getStatus()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        employee.getEmployeeId(),
                        saved.getEmployee().getEmployeeId()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        asset.getId(),
                        saved.getAsset().getId()),

                () -> org.junit.jupiter.api.Assertions.assertEquals(
                        TestConstants.REPLACEMENT_REASON,
                        saved.getReason())
        );
    }

    @Test
    void shouldRejectUnknownAssetForReplacementRequest() throws Exception {

        ReplacementRequestDTO request =
                ReplacementRequestBuilder.standard(
                        employee.getEmployeeId(),
                        99999L);

        mockMvc.perform(post("/requests/replacement")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectMissingPriorityForReplacementRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReplacementRequestDTO request =
                ReplacementRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        request.setPriority(null);

        mockMvc.perform(post("/requests/replacement")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isBadRequest())

                .andExpect(jsonPath("$.errors.priority")
                        .exists());
    }

    // ==========================================================
    // GET REQUEST
    // ==========================================================

    @Test
    void shouldGetRequestById() throws Exception {

        NewAssetRequestDTO dto =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        mockMvc.perform(post("/requests/new-asset")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken)

                        .contentType(json())

                        .content(toJson(dto)))

                .andExpect(status().isCreated());

        Request request =
                requestRepository
                        .findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        mockMvc.perform(get("/requests/{id}",
                        request.getRequestId())

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.requestId")
                        .value(request.getRequestId()))

                .andExpect(jsonPath("$.employeeId")
                        .value(employee.getEmployeeId()))

                .andExpect(jsonPath("$.requestType")
                        .value("NEW_ASSET"));
    }

    @Test
    void shouldRejectUnknownRequestId() throws Exception {

        mockMvc.perform(get("/requests/{id}", 99999L)

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectGetRequestWithoutJwt() throws Exception {

        mockMvc.perform(get("/requests/{id}", 1L))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectReplacementRequestWithoutJwt() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReplacementRequestDTO dto =
                ReplacementRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/replacement")

                        .contentType(json())

                        .content(toJson(dto)))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectReturnRequestForAvailableAsset() throws Exception {

        Asset asset = testDataFactory.createAsset();

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/return")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Asset must be assigned before this request can be created."));
    }

    @Test
    void shouldRejectRepairRequestForAvailableAsset() throws Exception {

        Asset asset = testDataFactory.createAsset();

        RepairRequestDTO request =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Asset must be assigned before this request can be created."));
    }

    @Test
    void shouldRejectReplacementRequestForAvailableAsset() throws Exception {

        Asset asset = testDataFactory.createAsset();

        ReplacementRequestDTO request =
                ReplacementRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/replacement")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Asset must be assigned before this request can be created."));
    }

    @Test
    void shouldRejectDuplicateRepairRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        RepairRequestDTO request =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/requests/repair")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("An active request already exists for this asset."));
    }

    @Test
    void shouldRejectDuplicateReturnRequest() throws Exception {

        Asset asset = testDataFactory.createAssignedAsset(employee);

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/return")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/requests/return")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("An active request already exists for this asset."));
    }

}