package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.dto.request.ManagerDecisionRequestDTO;
import org.app.itassetmanagementsystem.dto.response.ManagerDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.PendingApprovalDTO;
import org.app.itassetmanagementsystem.dto.response.RequestResponseDTO;
import org.app.itassetmanagementsystem.mapper.RequestMapper;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.service.ManagerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;

    private final RequestMapper requestMapper;

    // ==========================================================
    // Dashboard
    // ==========================================================

    @GetMapping("/dashboard")
    public ResponseEntity<ManagerDashboardDTO> getDashboard() {

        return ResponseEntity.ok(
                managerService.getDashboard());
    }

    // ==========================================================
    // Pending Requests
    // ==========================================================

    @GetMapping("/pending-requests")
    public ResponseEntity<List<PendingApprovalDTO>> getPendingRequests() {

        return ResponseEntity.ok(
                managerService.getPendingRequests());
    }

    // ==========================================================
    // Approve Request
    // ==========================================================

    @PutMapping("/requests/{requestId}/approve")
    public ResponseEntity<RequestResponseDTO> approveRequest(
            @PathVariable Long requestId,
            @Valid
            @RequestBody ManagerDecisionRequestDTO decision) {

        Request approvedRequest =
                managerService.approveRequest(
                        requestId,
                        decision.getManagerComments());

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(approvedRequest));
    }

    // ==========================================================
    // Reject Request
    // ==========================================================

    @PutMapping("/requests/{requestId}/reject")
    public ResponseEntity<RequestResponseDTO> rejectRequest(
            @PathVariable Long requestId,
            @Valid
            @RequestBody ManagerDecisionRequestDTO decision) {

        Request rejectedRequest =
                managerService.rejectRequest(
                        requestId,
                        decision.getManagerComments());

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(rejectedRequest));
    }
}