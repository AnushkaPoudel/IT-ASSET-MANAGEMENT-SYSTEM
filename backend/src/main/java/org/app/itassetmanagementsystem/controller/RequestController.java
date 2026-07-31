package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import org.app.itassetmanagementsystem.dto.request.ManagerDecisionRequestDTO;
import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.dto.response.AssetAssignmentResponseDTO;
import org.app.itassetmanagementsystem.dto.response.RequestResponseDTO;
import org.app.itassetmanagementsystem.mapper.AssetAssignmentMapper;
import org.app.itassetmanagementsystem.mapper.RequestMapper;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.service.AssetAssignmentService;
import org.app.itassetmanagementsystem.service.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/requests")
public class RequestController {

    private final RequestService requestService;
    private final AssetAssignmentService assetAssignmentService;
    private final RequestMapper requestMapper;
    private final AssetAssignmentMapper assetAssignmentMapper;

    public RequestController(
            RequestService requestService,
            AssetAssignmentService assetAssignmentService,
            RequestMapper requestMapper,
            AssetAssignmentMapper assetAssignmentMapper) {

        this.requestService = requestService;
        this.assetAssignmentService = assetAssignmentService;
        this.requestMapper = requestMapper;
        this.assetAssignmentMapper = assetAssignmentMapper;
    }

    // ==========================================================
    // Request Creation
    // ==========================================================

    @PostMapping("/return")
    public ResponseEntity<RequestResponseDTO> raiseReturnRequest(
            @Valid @RequestBody ReturnRequestDTO dto) {

        Request request = requestService.raiseReturnRequest(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestMapper.toResponseDTO(request));
    }

    @PostMapping("/repair")
    public ResponseEntity<RequestResponseDTO> raiseRepairRequest(
            @Valid @RequestBody RepairRequestDTO dto) {

        Request request = requestService.raiseRepairRequest(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestMapper.toResponseDTO(request));
    }

    @PostMapping("/replacement")
    public ResponseEntity<RequestResponseDTO> raiseReplacementRequest(
            @Valid @RequestBody ReplacementRequestDTO dto) {

        Request request = requestService.raiseReplacementRequest(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestMapper.toResponseDTO(request));
    }

    // ==========================================================
    // Request Approval
    // ==========================================================

    @PutMapping("/{id}/approve")
    public ResponseEntity<RequestResponseDTO> approveRequest(
            @PathVariable Long id,
            @Valid @RequestBody ManagerDecisionRequestDTO request) {

        Request updatedRequest =
                requestService.approveRequest(
                        id,
                        request.getManagerComments());

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(updatedRequest));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<RequestResponseDTO> rejectRequest(
            @PathVariable Long id,
            @Valid @RequestBody ManagerDecisionRequestDTO request) {

        Request updatedRequest =
                requestService.rejectRequest(
                        id,
                        request.getManagerComments());

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(updatedRequest));
    }

    @PutMapping("/{requestId}/return/approve")
    public ResponseEntity<RequestResponseDTO> approveReturnRequest(
            @PathVariable Long requestId) {

        Request request =
                requestService.approveReturnRequest(requestId);

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(request));
    }

    // ==========================================================
    // Replacement Workflow
    // ==========================================================

    @PutMapping("/replace/{requestId}/{replacementAssetId}")
    public ResponseEntity<AssetAssignmentResponseDTO> replaceAsset(
            @PathVariable Long requestId,
            @PathVariable Long replacementAssetId,
            @RequestParam String assignedBy,
            @RequestParam String comments) {

        AssetAssignment assignment =
                assetAssignmentService.replaceAsset(
                        requestId,
                        replacementAssetId,
                        assignedBy,
                        comments);

        return ResponseEntity.ok(
                assetAssignmentMapper.toResponseDTO(assignment));
    }

    // ==========================================================
    // Retrieval
    // ==========================================================

    @GetMapping("/pending")
    public ResponseEntity<List<RequestResponseDTO>> getPendingRequests() {

        List<Request> requests = requestService.getPendingRequests();

        return ResponseEntity.ok(
                requestMapper.toResponseDTOList(requests));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RequestResponseDTO> getRequestById(
            @PathVariable Long id) {

        Request request = requestService.getRequestById(id);

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(request));
    }
}