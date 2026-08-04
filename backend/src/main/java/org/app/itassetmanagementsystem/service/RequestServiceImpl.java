package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.enums.*;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.exception.InvalidRequestStateException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.app.itassetmanagementsystem.dto.request.NewAssetRequestDTO;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RequestServiceImpl implements RequestService {

    private final RequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;
    private final AssetRepository assetRepository;
    private final AssetAssignmentRepository assignmentRepository;

    public RequestServiceImpl(
            RequestRepository requestRepository,
            EmployeeRepository employeeRepository,
            AssetRepository assetRepository,
            AssetAssignmentRepository assignmentRepository) {

        this.requestRepository = requestRepository;
        this.employeeRepository = employeeRepository;
        this.assetRepository = assetRepository;
        this.assignmentRepository = assignmentRepository;
    }


    @Override
    @Transactional(readOnly = true)
    public List<Request> getPendingRequests() {
        return requestRepository.findByStatus(RequestStatus.PENDING_ADMIN);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Request> getAllRequests(RequestStatus status) {
        return status != null
                ? requestRepository.findByStatus(status)
                : requestRepository.findAll();
    }

    @Override
    @Transactional
    public Request raiseNewAssetRequest(NewAssetRequestDTO dto) {

        Employee employee =
                getEmployeeByIdOrThrow(dto.getEmployeeId());

        Request request = new Request();

        request.setEmployee(employee);

        request.setRequestedCategory(dto.getRequestedCategory());

        request.setRequestType(RequestType.NEW_ASSET);

        request.setPriority(dto.getPriority());

        request.setReason(dto.getReason());

        request.setStatus(RequestStatus.PENDING_MANAGER);

        LocalDateTime now = LocalDateTime.now();

        request.setCreatedAt(now);

        request.setUpdatedAt(now);

        return requestRepository.save(request);
    }

    @Override
    @Transactional
    public Request raiseReturnRequest(ReturnRequestDTO dto) {

        Employee employee = getEmployeeByIdOrThrow(dto.getEmployeeId());

        Asset asset = getAssetByIdOrThrow(dto.getAssetId());

        validateAssignedAsset(asset);

        validateAssetOwnership(employee, asset);

        validateNoActiveRequest(asset);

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

        if (request.getStatus() != RequestStatus.PENDING_ADMIN) {
            throw new InvalidRequestStateException(
                    "Only requests pending admin approval can be approved.");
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

        validateAssignedAsset(asset);

        validateAssetOwnership(employee, asset);

        validateNoActiveRequest(asset);

        return createRequest(
                employee,
                asset,
                dto.getReason(),
                dto.getPriority(),
                RequestType.REPAIR
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Request getRequestById(Long requestId) {
        return getRequestByIdOrThrow(requestId);
    }

    @Override
    @Transactional
    public Request raiseReplacementRequest(ReplacementRequestDTO dto) {

        Employee employee =
                getEmployeeByIdOrThrow(dto.getEmployeeId());

        Asset asset =
                getAssetByIdOrThrow(dto.getAssetId());

        validateAssignedAsset(asset);

        validateAssetOwnership(employee, asset);

        validateNoActiveRequest(asset);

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

        request.setRequestedCategory(null);

        request.setReason(reason);

        request.setPriority(priority);

        request.setRequestType(requestType);

        request.setStatus(RequestStatus.PENDING_MANAGER);

        LocalDateTime now = LocalDateTime.now();

        request.setCreatedAt(now);

        request.setUpdatedAt(now);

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

    private void validateAssignedAsset(Asset asset) {

        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new InvalidRequestStateException(
                    "Asset must be assigned before this request can be created.");
        }
    }

    private void validateNoActiveRequest(Asset asset) {

        if (requestRepository.existsByAsset_IdAndStatusIn(
                asset.getId(),
                List.of(
                        RequestStatus.PENDING_MANAGER,
                        RequestStatus.PENDING_ADMIN,
                        RequestStatus.APPROVED,
                        RequestStatus.IN_PROGRESS))) {

            throw new InvalidRequestStateException(
                    "An active request already exists for this asset.");
        }
    }
    private void validateAssetOwnership(
            Employee employee,
            Asset asset) {

        assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        asset.getId(),
                        employee.getEmployeeId(),
                        AssignmentStatus.ACTIVE)
                .orElseThrow(() ->
                        new InvalidRequestStateException(
                                "Asset does not belong to this employee."));
    }

    private void updateTimestamp(Request request) {
        request.setUpdatedAt(LocalDateTime.now());
    }
}