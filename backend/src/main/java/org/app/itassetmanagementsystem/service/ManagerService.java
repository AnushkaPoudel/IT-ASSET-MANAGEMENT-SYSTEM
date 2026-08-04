package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.EmployeeResponseDTO;
import org.app.itassetmanagementsystem.dto.response.ManagerDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.PendingApprovalDTO;
import org.app.itassetmanagementsystem.dto.response.RequestResponseDTO;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.model.Request;

import java.util.List;

public interface ManagerService {

    ManagerDashboardDTO getDashboard();

    List<PendingApprovalDTO> getPendingRequests();

    /** Employees who report directly to the authenticated manager. */
    List<EmployeeResponseDTO> getTeam();

    /** All requests raised by the manager's team, optionally filtered by status. */
    List<RequestResponseDTO> getTeamRequests(RequestStatus status);

    Request approveRequest(
            Long requestId,
            String managerComments);

    Request rejectRequest(
            Long requestId,
            String managerComments);
}