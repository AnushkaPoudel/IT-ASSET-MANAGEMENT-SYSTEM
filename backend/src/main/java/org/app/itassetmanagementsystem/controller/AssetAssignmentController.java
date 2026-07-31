package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.response.AssetAssignmentResponseDTO;
import org.app.itassetmanagementsystem.mapper.AssetAssignmentMapper;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.service.AssetAssignmentService;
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
    public AssetAssignmentResponseDTO assignAsset(
            @Valid @RequestBody AssignAssetRequestDTO request) {

        AssetAssignment assignment =
                assignmentService.assignAsset(request);

        return assignmentMapper.toResponseDTO(assignment);
    }

    @GetMapping("/employee/{employeeId}")
    public List<AssetAssignmentResponseDTO> getAssignmentsByEmployee(
            @PathVariable Long employeeId) {

        return assignmentMapper.toResponseDTOList(
                assignmentService.getAssignmentsByEmployee(employeeId));
    }

    @GetMapping("/active")
    public List<AssetAssignmentResponseDTO> getActiveAssignments() {

        return assignmentMapper.toResponseDTOList(
                assignmentService.getActiveAssignments());
    }

    @GetMapping("/asset/{assetId}")
    public List<AssetAssignmentResponseDTO> getAssetHistory(
            @PathVariable Long assetId) {

        return assignmentMapper.toResponseDTOList(
                assignmentService.getAssetHistory(assetId));
    }

    @PutMapping("/{assignmentId}/return")
    public AssetAssignmentResponseDTO returnAsset(
            @PathVariable Long assignmentId) {

        AssetAssignment assignment =
                assignmentService.returnAsset(assignmentId);

        return assignmentMapper.toResponseDTO(assignment);
    }

    @PutMapping("/replace")
    public AssetAssignmentResponseDTO replaceAsset(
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

        return assignmentMapper.toResponseDTO(assignment);
    }
}