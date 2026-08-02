package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.ManagerDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.PendingApprovalDTO;
import org.app.itassetmanagementsystem.model.Request;

import java.util.List;

public interface ManagerService {

    ManagerDashboardDTO getDashboard();

    List<PendingApprovalDTO> getPendingRequests();

    Request approveRequest(
            Long requestId,
            String managerComments);

    Request rejectRequest(
            Long requestId,
            String managerComments);
}