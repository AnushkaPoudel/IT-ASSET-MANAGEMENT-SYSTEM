package org.app.itassetmanagementsystem.controller;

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
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<EmployeeAssetHistoryDTO>> getEmployeeHistory(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                historyService.getEmployeeAssetHistory(employeeId));
    }

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<AssetAllocationHistoryDTO>> getAssetHistory(
            @PathVariable Long assetId) {

        return ResponseEntity.ok(
                historyService.getAssetAllocationHistory(assetId));
    }

    @GetMapping("/request/{employeeId}")
    public ResponseEntity<List<RequestHistoryDTO>> getRequestHistory(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                historyService.getRequestHistory(employeeId));
    }

    @GetMapping("/assignments/active")
    public ResponseEntity<List<ActiveAssignmentDTO>> getActiveAssignments() {

        return ResponseEntity.ok(
                historyService.getActiveAssignments());
    }

    @GetMapping("/reports/warranty")
    public ResponseEntity<List<WarrantyReportDTO>> getWarrantyReport() {

        return ResponseEntity.ok(
                historyService.getWarrantyReport());
    }

    @GetMapping("/reports/damaged")
    public ResponseEntity<List<DamagedAssetDTO>> getDamagedAssets() {

        return ResponseEntity.ok(
                historyService.getDamagedAssets());
    }
}