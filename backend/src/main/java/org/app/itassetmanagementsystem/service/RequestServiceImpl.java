package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.ReturnRequestDTO;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service

public class RequestServiceImpl implements RequestService {

    private final RequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;
    private final AssetRepository assetRepository;

    public RequestServiceImpl(RequestRepository requestRepository,
                              EmployeeRepository employeeRepository,
                              AssetRepository assetRepository) {

        this.requestRepository = requestRepository;
        this.employeeRepository = employeeRepository;
        this.assetRepository = assetRepository;
    }
    private Request createRequest(Employee employee,
                                  Asset asset,
                                  String reason,
                                  Priority priority,
                                  RequestType requestType) {

        Request request = new Request();

        request.setEmployee(employee);
        request.setAsset(asset);
        request.setReason(reason);

        request.setRequestType(requestType);
        request.setStatus(RequestStatus.PENDING);

        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        request.setPriority(priority);

        return requestRepository.save(request);
    }

    @Override
    public List<Request> getPendingRequests() {

        return requestRepository.findByStatus(RequestStatus.PENDING);

    }

    @Override
    public Request approveRequest(Long requestId, String managerComments) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException("Request not found with id : " + requestId));

        request.setStatus(RequestStatus.APPROVED);

        request.setManagerComments(managerComments);

        request.setUpdatedAt(LocalDateTime.now());

        return requestRepository.save(request);

    }

    @Override
    public Request rejectRequest(Long requestId, String managerComments) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException("Request not found with id : " + requestId));

        request.setStatus(RequestStatus.REJECTED);

        request.setManagerComments(managerComments);

        request.setUpdatedAt(LocalDateTime.now());

        return requestRepository.save(request);

    }
    @Override
    public Request raiseReturnRequest(ReturnRequestDTO dto) {

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(dto.getEmployeeId()));

        Asset asset = assetRepository.findById(dto.getAssetId())
                .orElseThrow(() ->
                        new AssetNotFoundException(dto.getAssetId()));

        return createRequest(
                employee,
                asset,
                dto.getReason(),
                null,
                RequestType.RETURN
        );


    }

    @Override
    public Request raiseRequest(Request request) {

        Employee employee = employeeRepository.findById(
                        request.getEmployee().getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                request.getEmployee().getEmployeeId()));

        Asset asset = assetRepository.findById(
                        request.getAsset().getId())
                .orElseThrow(() ->
                        new AssetNotFoundException(
                                request.getAsset().getId()));

        return createRequest(
                employee,
                asset,
                request.getReason(),
                request.getPriority(),
                request.getRequestType()
        );

    }

    @Override
    public Request approveReturnRequest(Long requestId) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if(request.getStatus() != RequestStatus.PENDING){
            throw new RuntimeException("Only pending requests can be approved.");
        }

        request.setStatus(RequestStatus.APPROVED);
        request.setUpdatedAt(LocalDateTime.now());

        return requestRepository.save(request);
    }

    @Override
    public Request raiseRepairRequest(RepairRequestDTO dto) {

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(dto.getEmployeeId()));

        Asset asset = assetRepository.findById(dto.getAssetId())
                .orElseThrow(() ->
                        new AssetNotFoundException(dto.getAssetId()));

        return createRequest(
                employee,
                asset,
                dto.getReason(),
                dto.getPriority(),
                RequestType.REPAIR
        );
    }
    @Override
    public Request getRequestById(Long requestId) {

        return requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException(requestId));

    }
    @Override
    public Request raiseReplacementRequest(
            ReplacementRequestDTO dto) {

        Employee employee =
                employeeRepository.findById(dto.getEmployeeId())
                        .orElseThrow(() ->
                                new EmployeeNotFoundException(dto.getEmployeeId()));

        Asset asset =
                assetRepository.findById(dto.getAssetId())
                        .orElseThrow(() ->
                                new AssetNotFoundException(dto.getAssetId()));

        return createRequest(
                employee,
                asset,
                dto.getReason(),
                dto.getPriority(),
                RequestType.REPLACEMENT
        );

    }
}