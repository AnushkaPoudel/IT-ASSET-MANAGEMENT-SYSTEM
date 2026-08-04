package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.AssignReplacementRequestDTO;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.exception.ActiveAssignmentNotFoundException;
import org.app.itassetmanagementsystem.exception.AssetAssignmentNotFoundException;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.AssetUnavailableException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.exception.InvalidRequestStateException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AssetAssignmentServiceImpl implements AssetAssignmentService {

    private final AssetAssignmentRepository assignmentRepository;
    private final AssetRepository assetRepository;
    private final RequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;

    public AssetAssignmentServiceImpl(
            AssetAssignmentRepository assignmentRepository,
            AssetRepository assetRepository,
            RequestRepository requestRepository,
            EmployeeRepository employeeRepository) {

        this.assignmentRepository = assignmentRepository;
        this.assetRepository = assetRepository;
        this.requestRepository = requestRepository;
        this.employeeRepository = employeeRepository;
    }

    // ==========================================================
    // Asset Assignment
    // ==========================================================

    @Override
    public AssetAssignment assignAsset(AssignAssetRequestDTO assignRequest) {

        Request request =
                getRequestByIdOrThrow(assignRequest.getRequestId());

        Employee employee =
                getEmployeeByIdOrThrow(assignRequest.getEmployeeId());

        Asset asset =
                getAssetByIdOrThrow(assignRequest.getAssetId());

        validatePendingAdminRequest(request);

        validateRequestEmployee(request, employee);

        if (request.getRequestType() == RequestType.NEW_ASSET) {

            validateRequestedCategory(request, asset);

            request.setAsset(asset);
        }

        validateAvailableAsset(asset);

        asset.setStatus(AssetStatus.ASSIGNED);
        assetRepository.save(asset);

        markRequestCompleted(request);

        AssetAssignment assignment =
                createAssignment(
                        employee,
                        asset,
                        request,
                        assignRequest.getExpectedReturnDate(),
                        assignRequest.getAssignedBy(),
                        assignRequest.getComments());

        return assignmentRepository.save(assignment);
    }

    // ==========================================================
    // Retrieval
    // ==========================================================

    @Override
    @Transactional(readOnly = true)
    public List<AssetAssignment> getAssignmentsByEmployee(Long employeeId) {

        return assignmentRepository.findByEmployeeEmployeeId(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetAssignment> getActiveAssignments() {

        return assignmentRepository.findByStatus(
                AssignmentStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetAssignment> getAssignments(AssignmentStatus status) {

        return status != null
                ? assignmentRepository.findByStatus(status)
                : assignmentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetAssignment> getAssetHistory(Long assetId) {

        return assignmentRepository.findByAsset_Id(assetId);
    }

    // ==========================================================
    // Return Asset
    // ==========================================================

    @Override
    public AssetAssignment returnAsset(Long requestId) {

        Request request =
                getRequestByIdOrThrow(requestId);

        if (request.getAsset() == null) {

            throw new InvalidRequestStateException(
                    "Return request is not linked to an asset.");
        }

        AssetAssignment assignment =
                assignmentRepository
                        .findByAsset_IdAndStatus(
                                request.getAsset().getId(),
                                AssignmentStatus.ACTIVE)
                        .orElseThrow(() ->
                                new ActiveAssignmentNotFoundException(
                                        request.getAsset().getId()));

        if (assignment.getStatus() == AssignmentStatus.RETURNED) {

            throw new InvalidRequestStateException(
                    "Asset has already been returned.");
        }


        if (request.getRequestType() != RequestType.RETURN) {

            throw new InvalidRequestStateException(
                    "This assignment is not linked to a return request.");
        }

        if (request.getStatus() != RequestStatus.APPROVED) {

            throw new InvalidRequestStateException(
                    "Return request must be approved by Admin before returning the asset.");
        }

        Asset asset =
                assignment.getAsset();
        if (asset == null) {

            throw new InvalidRequestStateException(
                    "Assignment is not linked to an asset.");
        }

        closeAssignment(assignment);

        asset.setStatus(AssetStatus.AVAILABLE);

        markRequestCompleted(request);

        assetRepository.save(asset);

        return assignmentRepository.save(assignment);
    }

    // ==========================================================
    // Replace Asset
    // ==========================================================

    @Override
    public AssetAssignment replaceAsset(
            Long requestId,
            AssignReplacementRequestDTO dto) {

        Request request =
                getRequestByIdOrThrow(requestId);

        validateReplacementRequest(request);

        Employee employee = request.getEmployee();

        Asset oldAsset = request.getAsset();

        if (oldAsset == null) {

            throw new InvalidRequestStateException(
                    "Replacement request is not linked to an asset.");
        }

        Asset newAsset =
                getAssetByIdOrThrow(dto.getReplacementAssetId());

        if (newAsset.getId().equals(oldAsset.getId())) {

            throw new InvalidRequestStateException(
                    "Replacement asset cannot be the same as the current asset.");
        }

        validateAvailableAsset(newAsset);

        AssetAssignment oldAssignment =
                getActiveAssignmentByAssetOrThrow(
                        oldAsset.getId());

        closeAssignment(oldAssignment);

        assignmentRepository.save(oldAssignment);

        oldAsset.setStatus(AssetStatus.DAMAGED);
        assetRepository.save(oldAsset);

        newAsset.setStatus(AssetStatus.ASSIGNED);
        assetRepository.save(newAsset);

        request.setAsset(newAsset);

        markRequestCompleted(request);

        AssetAssignment newAssignment =
                createAssignment(
                        employee,
                        newAsset,
                        request,
                        oldAssignment.getExpectedReturnDate(),
                        dto.getAssignedBy(),
                        dto.getComments());

        return assignmentRepository.save(newAssignment);
    }

    // ==========================================================
    // Lookup Helper Methods
    // ==========================================================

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

    private AssetAssignment getAssignmentByIdOrThrow(Long assignmentId) {

        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() ->
                        new AssetAssignmentNotFoundException(assignmentId));
    }

    private AssetAssignment getActiveAssignmentByAssetOrThrow(
            Long assetId) {

        return assignmentRepository
                .findByAsset_IdAndStatus(
                        assetId,
                        AssignmentStatus.ACTIVE)
                .orElseThrow(() ->
                        new ActiveAssignmentNotFoundException(assetId));
    }

    // ==========================================================
    // Validation Helper Methods
    // ==========================================================

    private void validatePendingAdminRequest(Request request) {

        if (request.getStatus() != RequestStatus.PENDING_ADMIN) {

            throw new InvalidRequestStateException(
                    "Only requests pending admin action can be processed.");
        }
    }

    private void validateAvailableAsset(Asset asset) {

        if (asset.getStatus() != AssetStatus.AVAILABLE) {

            throw new AssetUnavailableException(
                    "Asset is not available for assignment.");
        }
    }

    private void validateReplacementRequest(Request request) {

        if (request.getRequestType() != RequestType.REPLACEMENT) {

            throw new InvalidRequestStateException(
                    "This is not a replacement request.");
        }

        validatePendingAdminRequest(request);
    }

    private void validateRequestEmployee(
            Request request,
            Employee employee) {

        if (!request.getEmployee()
                .getEmployeeId()
                .equals(employee.getEmployeeId())) {

            throw new InvalidRequestStateException(
                    "Request does not belong to the selected employee.");
        }
    }

    private void validateRequestedCategory(
            Request request,
            Asset asset) {

        if (request.getRequestedCategory() == null) {

            throw new InvalidRequestStateException(
                    "Requested category is missing.");
        }

        if (asset.getCategory() != request.getRequestedCategory()) {

            throw new InvalidRequestStateException(
                    "Selected asset does not belong to the requested category.");
        }
    }

    // ==========================================================
    // Business Helper Methods
    // ==========================================================

    private AssetAssignment createAssignment(
            Employee employee,
            Asset asset,
            Request request,
            LocalDate expectedReturnDate,
            String assignedBy,
            String comments) {

        AssetAssignment assignment = new AssetAssignment();

        assignment.setEmployee(employee);
        assignment.setAsset(asset);
        assignment.setRequest(request);

        assignment.setAssignedDate(LocalDate.now());
        assignment.setExpectedReturnDate(expectedReturnDate);

        assignment.setStatus(AssignmentStatus.ACTIVE);

        assignment.setAssignedBy(assignedBy);
        assignment.setComments(comments);

        return assignment;
    }

    private void closeAssignment(AssetAssignment assignment) {

        assignment.setStatus(AssignmentStatus.RETURNED);
        assignment.setReturnedDate(LocalDate.now());
    }

    private void markRequestCompleted(Request request) {

        request.setStatus(RequestStatus.COMPLETED);
        request.setUpdatedAt(LocalDateTime.now());

        requestRepository.save(request);
    }
}