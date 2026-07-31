package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.exception.InvalidRequestStateException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RequestServiceImpl implements RequestService {

    private final RequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;
    private final AssetRepository assetRepository;

    public RequestServiceImpl(
            RequestRepository requestRepository,
            EmployeeRepository employeeRepository,
            AssetRepository assetRepository) {

        this.requestRepository = requestRepository;
        this.employeeRepository = employeeRepository;
        this.assetRepository = assetRepository;
    }

    @Override
    @Transactional
    public Request raiseRequest(Request request) {

        Employee employee = getEmployeeByIdOrThrow(
                request.getEmployee().getEmployeeId());

        Asset asset = getAssetByIdOrThrow(
                request.getAsset().getId());

        return createRequest(
                employee,
                asset,
                request.getReason(),
                request.getPriority(),
                request.getRequestType()
        );
    }

    @Override
    public List<Request> getPendingRequests() {
        return requestRepository.findByStatus(RequestStatus.PENDING);
    }

    @Override
    @Transactional
    public Request approveRequest(Long requestId, String managerComments) {

        return updateRequestStatus(
                requestId,
                RequestStatus.APPROVED,
                managerComments
        );
    }

    @Override
    @Transactional
    public Request rejectRequest(Long requestId, String managerComments) {

        return updateRequestStatus(
                requestId,
                RequestStatus.REJECTED,
                managerComments
        );
    }

    @Override
    @Transactional
    public Request raiseReturnRequest(ReturnRequestDTO dto) {

        Employee employee = getEmployeeByIdOrThrow(dto.getEmployeeId());
        Asset asset = getAssetByIdOrThrow(dto.getAssetId());

        return createRequest(
                employee,
                asset,
                dto.getReason(),
                null,
                RequestType.RETURN
        );
    }

    @Override
    @Transactional
    public Request approveReturnRequest(Long requestId) {

        Request request = getRequestByIdOrThrow(requestId);

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new InvalidRequestStateException(
                    "Only pending requests can be approved.");
        }

        request.setStatus(RequestStatus.APPROVED);
        updateTimestamp(request);

        return requestRepository.save(request);
    }

    @Override
    @Transactional
    public Request raiseRepairRequest(RepairRequestDTO dto) {

        Employee employee = getEmployeeByIdOrThrow(dto.getEmployeeId());
        Asset asset = getAssetByIdOrThrow(dto.getAssetId());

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
        return getRequestByIdOrThrow(requestId);
    }

    @Override
    @Transactional
    public Request raiseReplacementRequest(ReplacementRequestDTO dto) {

        Employee employee = getEmployeeByIdOrThrow(dto.getEmployeeId());
        Asset asset = getAssetByIdOrThrow(dto.getAssetId());

        return createRequest(
                employee,
                asset,
                dto.getReason(),
                dto.getPriority(),
                RequestType.REPLACEMENT
        );
    }

    // ==========================================================
    // Private Helper Methods
    // ==========================================================

    private Request createRequest(
            Employee employee,
            Asset asset,
            String reason,
            Priority priority,
            RequestType requestType) {

        Request request = new Request();

        request.setEmployee(employee);
        request.setAsset(asset);
        request.setReason(reason);
        request.setPriority(priority);

        request.setRequestType(requestType);
        request.setStatus(RequestStatus.PENDING);

        LocalDateTime now = LocalDateTime.now();
        request.setCreatedAt(now);
        request.setUpdatedAt(now);

        return requestRepository.save(request);
    }

    private Request updateRequestStatus(
            Long requestId,
            RequestStatus status,
            String managerComments) {

        Request request = getRequestByIdOrThrow(requestId);

        request.setStatus(status);
        request.setManagerComments(managerComments);

        updateTimestamp(request);

        return requestRepository.save(request);
    }

    private Employee getEmployeeByIdOrThrow(Long employeeId) {

        return employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(employeeId));
    }

    private Asset getAssetByIdOrThrow(Long assetId) {

        return assetRepository.findById(assetId)
                .orElseThrow(() ->
                        new AssetNotFoundException(assetId));
    }

    private Request getRequestByIdOrThrow(Long requestId) {

        return requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException(requestId));
    }

    private void updateTimestamp(Request request) {
        request.setUpdatedAt(LocalDateTime.now());
    }
}