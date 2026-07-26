package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.ReturnRequestDTO;
import org.app.itassetmanagementsystem.model.Request;

import java.util.List;

public interface RequestService {

    Request raiseRequest(Request request);

//    List<Request> getAllRequests();
//
//    Request getRequestById(Long id);
//
//    List<Request> getRequestsByEmployee(Long employeeId);

    List<Request> getPendingRequests();

    Request approveRequest(Long requestId, String managerComments);

    Request rejectRequest(Long requestId, String managerComments);

    Request raiseReturnRequest(ReturnRequestDTO dto);

    Request approveReturnRequest(Long requestId);

    Request raiseRepairRequest(RepairRequestDTO dto);

    Request getRequestById(Long requestId);

    Request raiseReplacementRequest(ReplacementRequestDTO dto);
}