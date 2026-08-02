package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.builder.AssetBuilder;
import org.app.itassetmanagementsystem.builder.NewAssetRequestBuilder;
import org.app.itassetmanagementsystem.builder.RepairRequestBuilder;
import org.app.itassetmanagementsystem.builder.ReturnRequestBuilder;
import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ManagerDecisionRequestDTO;
import org.app.itassetmanagementsystem.dto.request.NewAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;



public class HistoryIntegrationTest extends BaseIntegrationTest {

    private Employee admin;
    private Employee manager;
    private Employee employee;

    @BeforeEach
    void setup() {

        admin = testDataFactory.createAdmin();

        manager = testDataFactory.createManager(admin);

        employee = testDataFactory.createEmployee(manager);
    }

    private Asset assignNewAssetToEmployee() throws Exception {

        Asset asset = testDataFactory.createAsset();

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee.getEmployeeId());

        request.setRequestedCategory(asset.getCategory());

        mockMvc.perform(post("/requests/new-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated());

        Request dbRequest =
                requestRepository.findTopByOrderByRequestIdDesc()
                        .orElseThrow();

        ManagerDecisionRequestDTO decision =
                new ManagerDecisionRequestDTO();

        decision.setManagerComments("Approved");

        mockMvc.perform(
                        put("/managers/{managerId}/requests/{requestId}/approve",
                                manager.getEmployeeId(),
                                dbRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        AssignAssetRequestDTO assign =
                new AssignAssetRequestDTO();

        assign.setRequestId(dbRequest.getRequestId());
        assign.setEmployeeId(employee.getEmployeeId());
        assign.setAssetId(asset.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Initial Assignment");
        assign.setExpectedReturnDate(
                LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isCreated());

        return asset;
    }

    private void completeReturnWorkflow(
            Asset asset) throws Exception {

        ReturnRequestDTO request =
                ReturnRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/return")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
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
                                        TestConstants.BEARER
                                                + testTokenProvider.getManagerToken())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(toJson(decision)))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/admin/return/{requestId}",
                                returnRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());

        mockMvc.perform(
                        put("/admin/return/complete/{requestId}",
                                returnRequest.getRequestId())
                                .header(TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk());
    }




    ///////////////////////
    /// ///////////////////
    /// ////////////////////
    /// ////////////////
    /// /////////
    @Test
    void shouldReturnEmptyEmployeeHistory() throws Exception {

        mockMvc.perform(get("/history/employee/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnEmployeeHistoryAfterAssignment() throws Exception {

        assignNewAssetToEmployee();

        mockMvc.perform(get("/history/employee/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].assignmentStatus")
                        .value("ACTIVE"));
    }

    @Test
    void shouldReturnReturnedAssignmentInEmployeeHistory() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        completeReturnWorkflow(asset);

        mockMvc.perform(get("/history/employee/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assignmentStatus")
                        .value("RETURNED"))
                .andExpect(jsonPath("$[0].returnedDate")
                        .exists());
    }

    @Test
    void shouldReturnAssetAllocationHistory() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        mockMvc.perform(get("/history/asset/{assetId}",
                        asset.getId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].employeeCode")
                        .value(employee.getEmployeeCode()));
    }

    @Test
    void shouldReturnReturnedAllocationHistory() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        completeReturnWorkflow(asset);

        mockMvc.perform(get("/history/asset/{assetId}",
                        asset.getId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assignmentStatus")
                        .value("RETURNED"));
    }

    @Test
    void shouldReturnEmptyRequestHistory() throws Exception {

        mockMvc.perform(get("/history/requests/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnRepairRequestHistory() throws Exception {

        Asset asset =
                testDataFactory.createAssignedAsset();

        RepairRequestDTO repair =
                RepairRequestBuilder.standard(
                        employee.getEmployeeId(),
                        asset.getId());

        mockMvc.perform(post("/requests/repair")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(repair)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/history/requests/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].requestType")
                        .value("REPAIR"));
    }

    @Test
    void shouldReturnActiveAssignments() throws Exception {

        assignNewAssetToEmployee();

        mockMvc.perform(get("/history/active-assignments")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldNotReturnReturnedAssignmentsAsActive() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        completeReturnWorkflow(asset);

        mockMvc.perform(get("/history/active-assignments")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnEmptyDamagedAssetsReport() throws Exception {

        mockMvc.perform(get("/history/damaged-assets")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }


    @Test
    void shouldReturnWarrantyReport() throws Exception {

        assignNewAssetToEmployee();

        mockMvc.perform(get("/history/warranty")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].assetCode").exists())
                .andExpect(jsonPath("$[0].assetName").exists())
                .andExpect(jsonPath("$[0].warrantyExpiry").exists());
    }

    @Test
    void shouldReturnEmptyWarrantyReport() throws Exception {

        mockMvc.perform(get("/history/warranty")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnDamagedAsset() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        asset.setStatus(AssetStatus.DAMAGED);

        assetRepository.save(asset);

        mockMvc.perform(get("/history/damaged-assets")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].assetCode")
                        .value(asset.getAssetCode()));
    }

    @Test
    void shouldExcludeHealthyAssetsFromDamagedReport() throws Exception {

        testDataFactory.createAsset();

        mockMvc.perform(get("/history/damaged-assets")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldMapEmployeeNameCorrectly() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        mockMvc.perform(
                        get("/history/asset/{assetId}",
                                asset.getId())
                                .header(
                                        TestConstants.AUTHORIZATION,
                                        TestConstants.BEARER
                                                + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$.length()")
                        .value(1))

                .andExpect(jsonPath("$[0].employeeName")
                        .value(
                                employee.getFirstName()
                                        + " "
                                        + employee.getLastName()));
    }

    @Test
    void shouldMapDepartmentCorrectly() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        mockMvc.perform(get("/history/asset/{assetId}",
                        asset.getId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].department")
                        .value(employee.getDepartment()));
    }

    @Test
    void shouldMapCategoryCorrectly() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        mockMvc.perform(get("/history/employee/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category")
                        .value(asset.getCategory().name()));
    }

    @Test
    void shouldHaveNullReturnedDateForActiveAssignment() throws Exception {

        assignNewAssetToEmployee();

        mockMvc.perform(get("/history/employee/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].returnedDate")
                        .doesNotExist());
    }

    @Test
    void shouldHaveAssignedDate() throws Exception {

        assignNewAssetToEmployee();

        mockMvc.perform(get("/history/employee/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assignedDate")
                        .exists());
    }

    @Test
    void shouldMapAssetNameCorrectly() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        mockMvc.perform(get("/history/employee/{employeeId}",
                        employee.getEmployeeId())
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getEmployeeToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assetName")
                        .value(asset.getAssetName()));
    }

    @Test
    void shouldReturnMultipleActiveAssignments() throws Exception {

        assignNewAssetToEmployee();

        Employee employee2 =
                testDataFactory.createEmployee(manager);

        Asset asset2 =
                AssetBuilder.standardLaptop();

        asset2.setAssetCode("ACTIVE_ASSET_2");
        asset2.setSerialNumber("ACTIVE_SERIAL_2");
        asset2.setStatus(AssetStatus.AVAILABLE);

        asset2 = assetRepository.save(asset2);

        NewAssetRequestDTO request =
                NewAssetRequestBuilder.standard(
                        employee2.getEmployeeId());

        request.setRequestedCategory(asset2.getCategory());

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
        assign.setEmployeeId(employee2.getEmployeeId());
        assign.setAssetId(asset2.getId());
        assign.setAssignedBy("Admin");
        assign.setComments("Assigned");
        assign.setExpectedReturnDate(LocalDate.now().plusYears(2));

        mockMvc.perform(post("/admin/assign-asset")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(assign)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/history/active-assignments")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturnWarrantyReportOrderedByWarrantyExpiry() throws Exception {

        Asset asset1 =
                AssetBuilder.standardLaptop();

        asset1.setAssetCode("WARRANTY_1");
        asset1.setSerialNumber("SERIAL_W1");
        asset1.setWarrantyExpiry(LocalDate.now().plusYears(1));

        assetRepository.save(asset1);

        Asset asset2 =
                AssetBuilder.standardLaptop();

        asset2.setAssetCode("WARRANTY_2");
        asset2.setSerialNumber("SERIAL_W2");
        asset2.setWarrantyExpiry(LocalDate.now().plusYears(5));

        assetRepository.save(asset2);

        mockMvc.perform(get("/history/warranty")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].assetCode")
                        .value("WARRANTY_1"))
                .andExpect(jsonPath("$[1].assetCode")
                        .value("WARRANTY_2"));
    }

    @Test
    void shouldIncludeAssignedAssetsInWarrantyReport() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        mockMvc.perform(get("/history/warranty")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status")
                        .value("ASSIGNED"));
    }

    @Test
    void shouldReturnMultipleDamagedAssets() throws Exception {

        Asset asset1 =
                AssetBuilder.standardLaptop();

        asset1.setAssetCode("DAMAGED_1");
        asset1.setSerialNumber("SERIAL_D1");
        asset1.setStatus(AssetStatus.DAMAGED);

        assetRepository.save(asset1);

        Asset asset2 =
                AssetBuilder.standardLaptop();

        asset2.setAssetCode("DAMAGED_2");
        asset2.setSerialNumber("SERIAL_D2");
        asset2.setStatus(AssetStatus.DAMAGED);

        assetRepository.save(asset2);

        mockMvc.perform(get("/history/damaged-assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER
                                        + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldMapDamagedAssetBrandCorrectly() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        asset.setStatus(AssetStatus.DAMAGED);

        assetRepository.save(asset);

        mockMvc.perform(get("/history/damaged-assets")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].brand")
                        .value(asset.getBrand()));
    }

    @Test
    void shouldMapDamagedAssetModelCorrectly() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        asset.setStatus(AssetStatus.DAMAGED);

        assetRepository.save(asset);

        mockMvc.perform(get("/history/damaged-assets")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].model")
                        .value(asset.getModel()));
    }

    @Test
    void shouldMapDamagedAssetConditionCorrectly() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        asset.setStatus(AssetStatus.DAMAGED);

        assetRepository.save(asset);

        mockMvc.perform(get("/history/damaged-assets")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assetCondition")
                        .value(asset.getAssetCondition()));
    }

    @Test
    void shouldMapActiveAssignmentEmployeeCorrectly() throws Exception {

        assignNewAssetToEmployee();

        mockMvc.perform(get("/history/active-assignments")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeCode")
                        .value(employee.getEmployeeCode()))
                .andExpect(jsonPath("$[0].employeeName")
                        .value(employee.getFirstName() + " " + employee.getLastName()));
    }

    @Test
    void shouldMapActiveAssignmentAssetCorrectly() throws Exception {

        Asset asset =
                assignNewAssetToEmployee();

        mockMvc.perform(get("/history/active-assignments")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assetCode")
                        .value(asset.getAssetCode()))
                .andExpect(jsonPath("$[0].assetName")
                        .value(asset.getAssetName()));
    }

    @Test
    void shouldReturnExpectedReturnDate() throws Exception {

        assignNewAssetToEmployee();

        mockMvc.perform(get("/history/active-assignments")
                        .header(TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + testTokenProvider.getAdminToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].expectedReturnDate")
                        .exists());
    }


}