package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.dto.request.NewAssetRequestDTO;
import java.util.List;

public interface RequestService {

    // ==========================================================
    // Request Creation
    // ==========================================================


    Request raiseReturnRequest(ReturnRequestDTO dto);

    Request raiseRepairRequest(RepairRequestDTO dto);

    Request raiseReplacementRequest(ReplacementRequestDTO dto);

    Request raiseNewAssetRequest(NewAssetRequestDTO dto);

    // ==========================================================
    // Return Workflow
    // ==========================================================

    Request approveReturnRequest(Long requestId);

    // ==========================================================
    // Retrieval
    // ==========================================================

    List<Request> getPendingRequests();

    /** Returns all requests, optionally filtered by status. Null status returns every request. */
    List<Request> getAllRequests(RequestStatus status);

    Request getRequestById(Long requestId);
}