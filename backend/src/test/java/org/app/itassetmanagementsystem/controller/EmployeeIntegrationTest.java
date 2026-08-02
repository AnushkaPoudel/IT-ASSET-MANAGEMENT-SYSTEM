package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.dto.request.EmployeeRequestDTO;
import org.app.itassetmanagementsystem.enums.EmployeeStatus;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class EmployeeIntegrationTest extends BaseIntegrationTest {

    private String adminToken;

    private Employee admin;
    private Employee manager;
    private Employee employee;

    @BeforeEach
    void setupData() {

        admin = testDataFactory.createAdmin();
        manager = testDataFactory.createManager(admin);
        employee = testDataFactory.createEmployee(manager);

        adminToken = testTokenProvider.getAdminToken();
    }

    // ==========================================================
    // Helper
    // ==========================================================

    private EmployeeRequestDTO buildEmployeeRequest() {

        return EmployeeRequestDTO.builder()
                .employeeCode("EMP100")
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@company.com")
                .password("John@123")
                .phone("9999999999")
                .department(TestConstants.IT_DEPARTMENT)
                .designation("Software Engineer")
                .joiningDate(LocalDate.now())
                .role(Role.EMPLOYEE)
                .status(EmployeeStatus.ACTIVE)
                .managerId(manager.getEmployeeId())
                .build();
    }

    // ==========================================================
    // CREATE
    // ==========================================================

    @Test
    void shouldCreateEmployee() throws Exception {

        EmployeeRequestDTO request =
                buildEmployeeRequest();

        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isCreated())

                .andExpect(jsonPath("$.employeeId").exists())

                .andExpect(jsonPath("$.employeeCode")
                        .value("EMP100"))

                .andExpect(jsonPath("$.firstName")
                        .value("John"))

                .andExpect(jsonPath("$.lastName")
                        .value("Doe"))

                .andExpect(jsonPath("$.email")
                        .value("john.doe@company.com"))

                .andExpect(jsonPath("$.department")
                        .value(TestConstants.IT_DEPARTMENT))

                .andExpect(jsonPath("$.designation")
                        .value("Software Engineer"))

                .andExpect(jsonPath("$.role")
                        .value("EMPLOYEE"))

                .andExpect(jsonPath("$.status")
                        .value("ACTIVE"))

                .andExpect(jsonPath("$.managerId")
                        .value(manager.getEmployeeId()))

                .andExpect(jsonPath("$.managerName")
                        .value(
                                TestConstants.MANAGER_FIRST_NAME +
                                        " " +
                                        TestConstants.MANAGER_LAST_NAME
                        ));
    }

    // ==========================================================
    // GET BY ID
    // ==========================================================

    @Test
    void shouldGetEmployeeById() throws Exception {

        mockMvc.perform(get("/employees/" + employee.getEmployeeId())

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.employeeId")
                        .value(employee.getEmployeeId()))

                .andExpect(jsonPath("$.employeeCode")
                        .value(TestConstants.EMPLOYEE_CODE))

                .andExpect(jsonPath("$.email")
                        .value(TestConstants.EMPLOYEE_EMAIL))

                .andExpect(jsonPath("$.role")
                        .value("EMPLOYEE"));
    }

    // ==========================================================
    // GET ALL
    // ==========================================================

    @Test
    void shouldGetAllEmployees() throws Exception {

        mockMvc.perform(get("/employees")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.length()").value(3));
    }

    // ==========================================================
    // GET MANAGERS
    // ==========================================================

    @Test
    void shouldGetManagers() throws Exception {

        mockMvc.perform(get("/employees/managers")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$[0].role")
                        .value("MANAGER"));
    }

    // ==========================================================
    // UPDATE
    // ==========================================================

    @Test
    void shouldUpdateEmployee() throws Exception {

        EmployeeRequestDTO request =
                buildEmployeeRequest();

        request.setEmployeeCode(TestConstants.EMPLOYEE_CODE);
        request.setEmail(TestConstants.EMPLOYEE_EMAIL);

        request.setFirstName("Updated");

        request.setDesignation("Senior Software Engineer");

        mockMvc.perform(put("/employees/" + employee.getEmployeeId())

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.firstName")
                        .value("Updated"))

                .andExpect(jsonPath("$.designation")
                        .value("Senior Software Engineer"));
    }

    // ==========================================================
    // DELETE
    // ==========================================================

    @Test
    void shouldDeleteEmployee() throws Exception {

        EmployeeRequestDTO request =
                buildEmployeeRequest();

        String response = mockMvc.perform(post("/employees")

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)

                        .contentType(json())

                        .content(toJson(request)))

                .andReturn()

                .getResponse()

                .getContentAsString();

        Long employeeId =
                objectMapper.readTree(response)
                        .get("employeeId")
                        .asLong();

        mockMvc.perform(delete("/employees/" + employeeId)

                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isNoContent());
    }

    // ==========================================================
// DTO VALIDATION
// ==========================================================

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();
        request.setEmail(TestConstants.EMPLOYEE_EMAIL);

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Employee email already exists."));
    }

    @Test
    void shouldRejectDuplicateEmployeeCode() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();
        request.setEmployeeCode(TestConstants.EMPLOYEE_CODE);

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Employee code already exists."));
    }

    @Test
    void shouldRejectInvalidEmailFormat() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();
        request.setEmail("invalid-email");

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Validation Failed"))
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void shouldRejectBlankFirstName() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();
        request.setFirstName("");

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists());
    }

    @Test
    void shouldRejectBlankDepartment() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();
        request.setDepartment("");

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.department").exists());
    }

    @Test
    void shouldRejectBlankDesignation() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();
        request.setDesignation("");

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.designation").exists());
    }

    @Test
    void shouldRejectBlankPassword() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();
        request.setPassword("");

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    // ==========================================================
// BUSINESS RULES
// ==========================================================

    @Test
    void shouldRejectEmployeeWithoutManager() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();
        request.setManagerId(null);

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Every employee must be assigned to a manager."));
    }

    @Test
    void shouldRejectEmployeeAsOwnManager() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();

        request.setEmployeeCode("EMP200");
        request.setEmail("selfmanager@company.com");

        // Existing employee id is used as manager
        request.setManagerId(employee.getEmployeeId());

        // When + Then
        mockMvc.perform(put("/employees/" + employee.getEmployeeId())
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("An employee cannot be their own manager."));
    }

    @Test
    void shouldAllowAdminAsManager() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();

        request.setEmployeeCode("EMP201");
        request.setEmail("adminmanager@company.com");
        request.setManagerId(admin.getEmployeeId());

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.managerId")
                        .value(admin.getEmployeeId()));
    }

    @Test
    void shouldRejectInvalidManagerId() throws Exception {

        // Given
        EmployeeRequestDTO request = buildEmployeeRequest();

        request.setManagerId(99999L);

        // When + Then
        mockMvc.perform(post("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectDeleteManagerWithSubordinates() throws Exception {

        // Manager already has employee assigned in setup()

        mockMvc.perform(delete("/employees/" + manager.getEmployeeId())
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete employee because other employees are assigned to this manager."));
    }

    @Test
    void shouldReturnNotFoundForUnknownEmployee() throws Exception {

        mockMvc.perform(get("/employees/99999")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isNotFound());
    }
    // ==========================================================
// SECURITY
// ==========================================================

    @Test
    void shouldRejectRequestWithoutJwt() throws Exception {

        mockMvc.perform(get("/employees"))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectInvalidJwt() throws Exception {

        mockMvc.perform(get("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + "invalid.jwt.token"))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectManagerAccess() throws Exception {

        String managerToken =
                testTokenProvider.getManagerToken();

        mockMvc.perform(get("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + managerToken))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectEmployeeAccess() throws Exception {

        String employeeToken =
                testTokenProvider.getEmployeeToken();

        mockMvc.perform(get("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminAccess() throws Exception {

        mockMvc.perform(get("/employees")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isOk());
    }
}