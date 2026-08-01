package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.ManagerDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.PendingApprovalDTO;
import org.app.itassetmanagementsystem.model.Request;

import java.util.List;

public interface ManagerService {

    /**
     * Returns the dashboard of a manager.
     */
    ManagerDashboardDTO getDashboard(Long managerId);

    /**
     * Returns all pending requests belonging to
     * employees reporting to this manager.
     */
    List<PendingApprovalDTO> getPendingRequests(Long managerId);

    /**
     * Approves a request.
     */
    Request approveRequest(
            Long managerId,
            Long requestId,
            String managerComments);

    /**
     * Rejects a request.
     */
    Request rejectRequest(
            Long managerId,
            Long requestId,
            String managerComments);

}