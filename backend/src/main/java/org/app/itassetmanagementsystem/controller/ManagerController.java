package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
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
@RequestMapping("/managers")
public class ManagerController {

    private final ManagerService managerService;
    private final RequestMapper requestMapper;

    public ManagerController(
            ManagerService managerService,
            RequestMapper requestMapper) {

        this.managerService = managerService;
        this.requestMapper = requestMapper;
    }

    // ==========================================================
    // Dashboard
    // ==========================================================

    @GetMapping("/{managerId}/dashboard")
    public ResponseEntity<ManagerDashboardDTO> getDashboard(
            @PathVariable Long managerId) {

        ManagerDashboardDTO dashboard =
                managerService.getDashboard(managerId);

        return ResponseEntity.ok(dashboard);
    }

    // ==========================================================
    // Pending Requests
    // ==========================================================

    @GetMapping("/{managerId}/pending-requests")
    public ResponseEntity<List<PendingApprovalDTO>> getPendingRequests(
            @PathVariable Long managerId) {

        List<PendingApprovalDTO> requests =
                managerService.getPendingRequests(managerId);

        return ResponseEntity.ok(requests);
    }

    // ==========================================================
    // Approve Request
    // ==========================================================

    @PutMapping("/{managerId}/requests/{requestId}/approve")
    public ResponseEntity<RequestResponseDTO> approveRequest(
            @PathVariable Long managerId,
            @PathVariable Long requestId,
            @Valid
            @RequestBody
            ManagerDecisionRequestDTO decision) {

        Request approvedRequest =
                managerService.approveRequest(
                        managerId,
                        requestId,
                        decision.getManagerComments());

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(approvedRequest));
    }

    // ==========================================================
    // Reject Request
    // ==========================================================

    @PutMapping("/{managerId}/requests/{requestId}/reject")
    public ResponseEntity<RequestResponseDTO> rejectRequest(
            @PathVariable Long managerId,
            @PathVariable Long requestId,
            @Valid
            @RequestBody
            ManagerDecisionRequestDTO decision) {

        Request rejectedRequest =
                managerService.rejectRequest(
                        managerId,
                        requestId,
                        decision.getManagerComments());

        return ResponseEntity.ok(
                requestMapper.toResponseDTO(rejectedRequest));
    }
}