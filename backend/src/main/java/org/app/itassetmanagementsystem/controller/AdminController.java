package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.AssignReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.response.ActiveAssignmentDTO;
import org.app.itassetmanagementsystem.dto.response.AssetAssignmentResponseDTO;
import org.app.itassetmanagementsystem.dto.response.DamagedAssetDTO;
import org.app.itassetmanagementsystem.dto.response.RequestResponseDTO;
import org.app.itassetmanagementsystem.dto.response.WarrantyReportDTO;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.mapper.AssetAssignmentMapper;
import org.app.itassetmanagementsystem.mapper.AssetMapper;
import org.app.itassetmanagementsystem.mapper.RequestMapper;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.service.AssetAssignmentService;
import org.app.itassetmanagementsystem.service.AssetService;
import org.app.itassetmanagementsystem.service.HistoryService;
import org.app.itassetmanagementsystem.dto.response.AssetResponseDTO;
import org.app.itassetmanagementsystem.service.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final RequestService requestService;
    private final AssetAssignmentService assetAssignmentService;
    private final AssetService assetService;
    private final HistoryService historyService;

    private final RequestMapper requestMapper;
    private final AssetAssignmentMapper assignmentMapper;
    private final AssetMapper assetMapper;

    public AdminController(
            RequestService requestService,
            AssetAssignmentService assetAssignmentService,
            AssetService assetService,
            HistoryService historyService,
            RequestMapper requestMapper,
            AssetAssignmentMapper assignmentMapper,
            AssetMapper assetMapper) {

        this.requestService = requestService;
        this.assetAssignmentService = assetAssignmentService;
        this.assetService = assetService;
        this.historyService = historyService;
        this.requestMapper = requestMapper;
        this.assignmentMapper = assignmentMapper;
        this.assetMapper = assetMapper;
    }

    // ==========================================================
    // Pending Admin Requests
    // ==========================================================

    @GetMapping("/pending-requests")
    @Transactional(readOnly = true)
    public ResponseEntity<List<RequestResponseDTO>> getPendingRequests() {

        return ResponseEntity.ok(
                requestMapper.toResponseDTOList(
                        requestService.getPendingRequests()));
    }

    // ==========================================================
    // All Requests (optionally filtered by status)
    // ==========================================================

    @GetMapping("/requests")
    @Transactional(readOnly = true)
    public ResponseEntity<List<RequestResponseDTO>> getAllRequests(
            @RequestParam(required = false) RequestStatus status) {

        return ResponseEntity.ok(
                requestMapper.toResponseDTOList(
                        requestService.getAllRequests(status)));
    }

    // ==========================================================
    // Assign Asset
    // ==========================================================

    @PostMapping("/assign-asset")
    public ResponseEntity<AssetAssignmentResponseDTO> assignAsset(
            @Valid @RequestBody AssignAssetRequestDTO dto) {

        AssetAssignment assignment =
                assetAssignmentService.assignAsset(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentMapper.toResponseDTO(assignment));
    }

    // ==========================================================
    // Replace Asset
    // ==========================================================

    @PutMapping("/replacement/{requestId}")
    @Transactional
    public ResponseEntity<AssetAssignmentResponseDTO> replaceAsset(
            @PathVariable Long requestId,
            @Valid @RequestBody AssignReplacementRequestDTO dto) {

        AssetAssignment assignment =
                assetAssignmentService.replaceAsset(
                        requestId,
                        dto);

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTO(assignment));
    }

    // ==========================================================
    // Approve Return Request
    // ==========================================================

    @PutMapping("/return/{requestId}")
    @Transactional
    public ResponseEntity<RequestResponseDTO> approveReturnRequest(
            @PathVariable Long requestId) {

        Request request =
                requestService.approveReturnRequest(requestId);

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(request));
    }



    @PutMapping("/return-asset/{assignmentId}")
    @Transactional
    public ResponseEntity<AssetAssignmentResponseDTO> returnAsset(
            @PathVariable Long assignmentId) {

        AssetAssignment assignment =
                assetAssignmentService.returnAsset(
                        assignmentId);

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTO(
                        assignment));
    }

    // ==========================================================
    // Start Repair
    // ==========================================================

    @PutMapping("/repair/start/{requestId}")
    public ResponseEntity<AssetResponseDTO> startRepair(
            @PathVariable Long requestId) {

        Asset asset =
                assetService.startRepair(requestId);

        return ResponseEntity.ok(
                assetMapper.toResponseDTO(asset));
    }

    // ==========================================================
    // Complete Repair
    // ==========================================================

    @PutMapping("/repair/complete/{requestId}")
    public ResponseEntity<AssetResponseDTO> completeRepair(
            @PathVariable Long requestId) {

        Asset asset =
                assetService.completeRepair(requestId);

        return ResponseEntity.ok(
                assetMapper.toResponseDTO(asset));
    }

    // ==========================================================
    // Active Assignments
    // ==========================================================

    @GetMapping("/active-assignments")
    public ResponseEntity<List<ActiveAssignmentDTO>> getActiveAssignments() {

        return ResponseEntity.ok(
                historyService.getActiveAssignments());
    }

    // ==========================================================
    // All Assignments (optionally filtered by status)
    // ==========================================================

    @GetMapping("/assignments")
    @Transactional(readOnly = true)
    public ResponseEntity<List<AssetAssignmentResponseDTO>> getAssignments(
            @RequestParam(required = false) AssignmentStatus status) {

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTOList(
                        assetAssignmentService.getAssignments(status)));
    }

    // ==========================================================
    // Warranty Report
    // ==========================================================

    @GetMapping("/reports/warranty")
    public ResponseEntity<List<WarrantyReportDTO>> getWarrantyReport() {

        return ResponseEntity.ok(
                historyService.getWarrantyReport());
    }

    // ==========================================================
    // Damaged Assets Report
    // ==========================================================

    @GetMapping("/reports/damaged")
    public ResponseEntity<List<DamagedAssetDTO>> getDamagedAssets() {

        return ResponseEntity.ok(
                historyService.getDamagedAssets());
    }
    // ==========================================================
    // Complete Return
    // ==========================================================

    @PutMapping("/return/complete/{requestId}")
    @Transactional
    public ResponseEntity<AssetAssignmentResponseDTO> completeReturn(
            @PathVariable Long requestId) {

        AssetAssignment assignment =
                assetAssignmentService.returnAsset(requestId);

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTO(assignment));
    }
}