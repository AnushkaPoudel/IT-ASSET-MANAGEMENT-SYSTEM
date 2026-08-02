package org.app.itassetmanagementsystem.controller;

import org.app.itassetmanagementsystem.builder.AssetRequestBuilder;
import org.app.itassetmanagementsystem.config.BaseIntegrationTest;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AssetIntegrationTest extends BaseIntegrationTest {

    private String adminToken;

    @BeforeEach
    void setupData() {

        testDataFactory.createAdmin();

        adminToken = testTokenProvider.getAdminToken();
    }

    // ==========================================================
    // CREATE
    // ==========================================================

    @Test
    void shouldCreateAsset_WhenRequestIsValid() throws Exception {

        var request =
                AssetRequestBuilder.standardLaptop();

        mockMvc.perform(post("/assets")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assetCode").value("AST001"))
                .andExpect(jsonPath("$.assetName").value("Dell Latitude 5440"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    // ==========================================================
    // GET
    // ==========================================================

    @Test
    void shouldGetAssetById_WhenAssetExists() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        mockMvc.perform(get("/assets/" + asset.getId())
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(asset.getId()))
                .andExpect(jsonPath("$.assetCode").value(asset.getAssetCode()))
                .andExpect(jsonPath("$.serialNumber").value(asset.getSerialNumber()));
    }

    @Test
    void shouldReturnNotFound_WhenAssetDoesNotExist() throws Exception {

        mockMvc.perform(get("/assets/99999")
                        .header("Authorization", "Bearer " + adminToken))

                .andExpect(status().isNotFound());
    }

    @Test
    void shouldGetAllAssets() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        mockMvc.perform(get("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].assetCode")
                        .value(asset.getAssetCode()))
                .andExpect(jsonPath("$[0].serialNumber")
                        .value(asset.getSerialNumber()));
    }

    // ==========================================================
    // UPDATE
    // ==========================================================

    @Test
    void shouldUpdateAsset_WhenRequestIsValid() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        var request =
                AssetRequestBuilder.standardLaptop();

        request.setAssetName("HP EliteBook");

        mockMvc.perform(put("/assets/" + asset.getId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName")
                        .value("HP EliteBook"));
    }

    // ==========================================================
    // DELETE
    // ==========================================================

    @Test
    void shouldDeleteAvailableAsset() throws Exception {

        Asset asset =
                testDataFactory.createAsset();

        mockMvc.perform(delete("/assets/" + asset.getId())
                        .header("Authorization", "Bearer " + adminToken))

                .andExpect(status().isNoContent());

        mockMvc.perform(get("/assets/" + asset.getId())
                        .header("Authorization", "Bearer " + adminToken))

                .andExpect(status().isNotFound());
    }
    // ==========================================================
// VALIDATION
// ==========================================================

    @Test
    void shouldRejectDuplicateAssetCode() throws Exception {

        Asset existingAsset =
                testDataFactory.createAsset();

        var request =
                AssetRequestBuilder.standardLaptop();

        request.setAssetCode(
                existingAsset.getAssetCode());

        request.setSerialNumber("SN-20001");

        mockMvc.perform(post("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Asset code already exists."));
    }

    @Test
    void shouldRejectDuplicateSerialNumber() throws Exception {

        Asset existingAsset =
                testDataFactory.createAsset();

        var request =
                AssetRequestBuilder.standardLaptop();

        request.setAssetCode("AST002");

        request.setSerialNumber(
                existingAsset.getSerialNumber());

        mockMvc.perform(post("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Serial number already exists."));
    }

    @Test
    void shouldRejectBlankAssetCode() throws Exception {

        var request = AssetRequestBuilder.standardLaptop();

        request.setAssetCode("");

        mockMvc.perform(post("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.assetCode").exists());
    }

    @Test
    void shouldRejectBlankAssetName() throws Exception {

        var request = AssetRequestBuilder.standardLaptop();

        request.setAssetName("");

        mockMvc.perform(post("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.assetName").exists());
    }

    @Test
    void shouldRejectBlankSerialNumber() throws Exception {

        var request = AssetRequestBuilder.standardLaptop();

        request.setSerialNumber("");

        mockMvc.perform(post("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.serialNumber").exists());
    }

    @Test
    void shouldRejectNullCategory() throws Exception {

        var request = AssetRequestBuilder.standardLaptop();

        request.setCategory(null);

        mockMvc.perform(post("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.category").exists());
    }

    @Test
    void shouldRejectWarrantyBeforePurchaseDate() throws Exception {

        var request = AssetRequestBuilder.standardLaptop();

        request.setPurchaseDate(LocalDate.of(2025, 5, 10));
        request.setWarrantyExpiry(LocalDate.of(2024, 5, 10));

        mockMvc.perform(post("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken)
                        .contentType(json())
                        .content(toJson(request)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Warranty expiry date must be on or after the purchase date."));
    }
    // ==========================================================
// SECURITY
// ==========================================================

    @Test
    void shouldRejectRequestWithoutJwt() throws Exception {

        mockMvc.perform(get("/assets"))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectInvalidJwt() throws Exception {

        mockMvc.perform(get("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + "invalid.jwt.token"))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectManagerAccess() throws Exception {

        String managerToken =
                testTokenProvider.getManagerToken();

        mockMvc.perform(get("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + managerToken))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectEmployeeAccess() throws Exception {

        String employeeToken =
                testTokenProvider.getEmployeeToken();

        mockMvc.perform(get("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + employeeToken))

                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAdminAccess() throws Exception {

        mockMvc.perform(get("/assets")
                        .header(
                                TestConstants.AUTHORIZATION,
                                TestConstants.BEARER + adminToken))

                .andExpect(status().isOk());
    }
}