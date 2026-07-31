package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.model.Request;

import java.util.List;

public interface RequestService {

    // ==========================================================
    // Request Creation
    // ==========================================================

    Request raiseRequest(Request request);

    Request raiseReturnRequest(ReturnRequestDTO dto);

    Request raiseRepairRequest(RepairRequestDTO dto);

    Request raiseReplacementRequest(ReplacementRequestDTO dto);

    // ==========================================================
    // Approval Workflow
    // ==========================================================

    Request approveRequest(Long requestId, String managerComments);

    Request rejectRequest(Long requestId, String managerComments);

    Request approveReturnRequest(Long requestId);

    // ==========================================================
    // Retrieval
    // ==========================================================

    List<Request> getPendingRequests();

    Request getRequestById(Long requestId);
}