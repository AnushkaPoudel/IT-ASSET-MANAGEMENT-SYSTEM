package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.dto.auth.LoginRequestDTO;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AuthenticationIntegrationTest extends BaseIntegrationTest {

    @BeforeEach
    void setupData() {

        Employee admin = testDataFactory.createAdmin();
        Employee manager = testDataFactory.createManager(admin);
        testDataFactory.createEmployee(manager);
    }

    // ==========================================================
    // Successful Login
    // ==========================================================

    @Test
    void shouldLoginAsAdmin() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(TestConstants.ADMIN_EMAIL);
        request.setPassword(TestConstants.ADMIN_PASSWORD);

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(json()))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.employeeId").exists())
                .andExpect(jsonPath("$.employeeCode").value(TestConstants.ADMIN_CODE))
                .andExpect(jsonPath("$.employeeName").value(
                        TestConstants.ADMIN_FIRST_NAME + " " + TestConstants.ADMIN_LAST_NAME))
                .andExpect(jsonPath("$.email").value(TestConstants.ADMIN_EMAIL))
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldLoginAsManager() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(TestConstants.MANAGER_EMAIL);
        request.setPassword(TestConstants.MANAGER_PASSWORD);

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.employeeId").exists())
                .andExpect(jsonPath("$.employeeCode").value(TestConstants.MANAGER_CODE))
                .andExpect(jsonPath("$.employeeName").value(
                        TestConstants.MANAGER_FIRST_NAME + " " + TestConstants.MANAGER_LAST_NAME))
                .andExpect(jsonPath("$.email").value(TestConstants.MANAGER_EMAIL))
                .andExpect(jsonPath("$.role").value("MANAGER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldLoginAsEmployee() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(TestConstants.EMPLOYEE_EMAIL);
        request.setPassword(TestConstants.EMPLOYEE_PASSWORD);

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.employeeId").exists())
                .andExpect(jsonPath("$.employeeCode").value(TestConstants.EMPLOYEE_CODE))
                .andExpect(jsonPath("$.employeeName").value(
                        TestConstants.EMPLOYEE_FIRST_NAME + " " + TestConstants.EMPLOYEE_LAST_NAME))
                .andExpect(jsonPath("$.email").value(TestConstants.EMPLOYEE_EMAIL))
                .andExpect(jsonPath("$.role").value("EMPLOYEE"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    // ==========================================================
    // Authentication Failure
    // ==========================================================

    @Test
    void shouldRejectWrongPassword() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(TestConstants.ADMIN_EMAIL);
        request.setPassword("WrongPassword");

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Invalid email or password."));
    }

    @Test
    void shouldRejectUnknownEmail() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("unknown@company.com");
        request.setPassword("Password123");

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Invalid email or password."));
    }

    // ==========================================================
    // Validation
    // ==========================================================

    @Test
    void shouldRejectEmptyEmail() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("");
        request.setPassword(TestConstants.ADMIN_PASSWORD);

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Validation Failed"))
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void shouldRejectEmptyPassword() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(TestConstants.ADMIN_EMAIL);
        request.setPassword("");

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Validation Failed"))
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void shouldRejectInvalidEmailFormat() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("invalid-email");
        request.setPassword(TestConstants.ADMIN_PASSWORD);

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Validation Failed"))
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void shouldRejectMissingRequestBody() throws Exception {

        mockMvc.perform(post("/auth/login")
                        .contentType(json()))
                .andExpect(status().isBadRequest());
    }

    // ==========================================================
    // Response Validation
    // ==========================================================

    @Test
    void shouldReturnJsonResponse() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(TestConstants.ADMIN_EMAIL);
        request.setPassword(TestConstants.ADMIN_PASSWORD);

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(json()));
    }

    @Test
    void shouldReturnJwtToken() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(TestConstants.ADMIN_EMAIL);
        request.setPassword(TestConstants.ADMIN_PASSWORD);

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void shouldNotExposePasswordInResponse() throws Exception {

        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail(TestConstants.ADMIN_EMAIL);
        request.setPassword(TestConstants.ADMIN_PASSWORD);

        mockMvc.perform(post("/auth/login")
                        .contentType(json())
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());
    }
}