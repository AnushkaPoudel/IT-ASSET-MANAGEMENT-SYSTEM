package org.app.itassetmanagementsystem.controller;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.dto.response.ActiveAssignmentDTO;
import org.app.itassetmanagementsystem.dto.response.AssetAllocationHistoryDTO;
import org.app.itassetmanagementsystem.dto.response.DamagedAssetDTO;
import org.app.itassetmanagementsystem.dto.response.EmployeeAssetHistoryDTO;
import org.app.itassetmanagementsystem.dto.response.RequestHistoryDTO;
import org.app.itassetmanagementsystem.dto.response.WarrantyReportDTO;
import org.app.itassetmanagementsystem.service.HistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    // ==========================================================
    // Employee History
    // ==========================================================

    @GetMapping("/my-assets")
    public ResponseEntity<List<EmployeeAssetHistoryDTO>>
    getEmployeeHistory() {

        return ResponseEntity.ok(
                historyService.getEmployeeAssetHistory());
    }

    @GetMapping("/my-requests")
    public ResponseEntity<List<RequestHistoryDTO>>
    getRequestHistory() {

        return ResponseEntity.ok(
                historyService.getRequestHistory());
    }

    // ==========================================================
    // Admin / Manager History
    // ==========================================================

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<AssetAllocationHistoryDTO>>
    getAssetHistory(
            @PathVariable Long assetId) {

        return ResponseEntity.ok(
                historyService.getAssetAllocationHistory(assetId));
    }

    @GetMapping("/active-assignments")
    public ResponseEntity<List<ActiveAssignmentDTO>>
    getActiveAssignments() {

        return ResponseEntity.ok(
                historyService.getActiveAssignments());
    }

    @GetMapping("/warranty")
    public ResponseEntity<List<WarrantyReportDTO>>
    getWarrantyReport() {

        return ResponseEntity.ok(
                historyService.getWarrantyReport());
    }

    @GetMapping("/damaged-assets")
    public ResponseEntity<List<DamagedAssetDTO>>
    getDamagedAssets() {

        return ResponseEntity.ok(
                historyService.getDamagedAssets());
    }
}