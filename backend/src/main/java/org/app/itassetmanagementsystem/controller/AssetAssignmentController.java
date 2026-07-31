package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.response.AssetAssignmentResponseDTO;
import org.app.itassetmanagementsystem.mapper.AssetAssignmentMapper;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.service.AssetAssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assignments")
public class AssetAssignmentController {

    private final AssetAssignmentService assignmentService;
    private final AssetAssignmentMapper assignmentMapper;

    public AssetAssignmentController(
            AssetAssignmentService assignmentService,
            AssetAssignmentMapper assignmentMapper) {

        this.assignmentService = assignmentService;
        this.assignmentMapper = assignmentMapper;
    }

    @PostMapping
    public ResponseEntity<AssetAssignmentResponseDTO> assignAsset(
            @Valid @RequestBody AssignAssetRequestDTO request) {

        AssetAssignment assignment =
                assignmentService.assignAsset(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assignmentMapper.toResponseDTO(assignment));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<AssetAssignmentResponseDTO>> getAssignmentsByEmployee(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTOList(
                        assignmentService.getAssignmentsByEmployee(employeeId)));
    }

    @GetMapping("/active")
    public ResponseEntity<List<AssetAssignmentResponseDTO>> getActiveAssignments() {

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTOList(
                        assignmentService.getActiveAssignments()));
    }

    @GetMapping("/asset/{assetId}")
    public ResponseEntity<List<AssetAssignmentResponseDTO>> getAssetHistory(
            @PathVariable Long assetId) {

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTOList(
                        assignmentService.getAssetHistory(assetId)));
    }

    @PutMapping("/{assignmentId}/return")
    public ResponseEntity<AssetAssignmentResponseDTO> returnAsset(
            @PathVariable Long assignmentId) {

        AssetAssignment assignment =
                assignmentService.returnAsset(assignmentId);

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTO(assignment));
    }

    @PutMapping("/replace")
    public ResponseEntity<AssetAssignmentResponseDTO> replaceAsset(
            @RequestParam Long requestId,
            @RequestParam Long replacementAssetId,
            @RequestParam String assignedBy,
            @RequestParam(required = false) String comments) {

        AssetAssignment assignment =
                assignmentService.replaceAsset(
                        requestId,
                        replacementAssetId,
                        assignedBy,
                        comments);

        return ResponseEntity.ok(
                assignmentMapper.toResponseDTO(assignment));
    }
}