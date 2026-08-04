package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.dto.request.ManagerDecisionRequestDTO;
import org.app.itassetmanagementsystem.dto.response.EmployeeResponseDTO;
import org.app.itassetmanagementsystem.dto.response.ManagerDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.PendingApprovalDTO;
import org.app.itassetmanagementsystem.dto.response.RequestResponseDTO;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.mapper.RequestMapper;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.service.ManagerService;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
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
    // Team
    // ==========================================================

    @GetMapping("/team")
    public ResponseEntity<List<EmployeeResponseDTO>> getTeam() {

        return ResponseEntity.ok(
                managerService.getTeam());
    }

    // ==========================================================
    // Team Requests (history — every status)
    // ==========================================================

    @GetMapping("/requests")
    public ResponseEntity<List<RequestResponseDTO>> getTeamRequests(
            @RequestParam(required = false) RequestStatus status) {

        return ResponseEntity.ok(
                managerService.getTeamRequests(status));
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
    @Transactional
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
    @Transactional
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
