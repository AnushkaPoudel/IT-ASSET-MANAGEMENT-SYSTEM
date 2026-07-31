package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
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
import java.util.List;

@Service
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

    @Override
    @Transactional
    public AssetAssignment assignAsset(AssignAssetRequestDTO assignRequest) {

        Employee employee =
                getEmployeeByIdOrThrow(assignRequest.getEmployeeId());

        Asset asset =
                getAssetByIdOrThrow(assignRequest.getAssetId());

        Request request =
                getRequestByIdOrThrow(assignRequest.getRequestId());

        validateApprovedRequest(request);
        validateAvailableAsset(asset);
        validateRequestEmployee(request, employee);

        asset.setStatus(AssetStatus.ASSIGNED);
        assetRepository.save(asset);

        markRequestCompleted(request);

        AssetAssignment assignment = createAssignment(
                employee,
                asset,
                request,
                assignRequest.getExpectedReturnDate(),
                assignRequest.getAssignedBy(),
                assignRequest.getComments());

        return assignmentRepository.save(assignment);
    }

    @Override
    public List<AssetAssignment> getAssignmentsByEmployee(Long employeeId) {
        return assignmentRepository.findByEmployeeEmployeeId(employeeId);
    }

    @Override
    public List<AssetAssignment> getActiveAssignments() {
        return assignmentRepository.findByStatus(
                AssignmentStatus.ACTIVE);
    }

    @Override
    public List<AssetAssignment> getAssetHistory(Long assetId) {
        return assignmentRepository.findByAsset_Id(assetId);
    }

    @Override
    @Transactional
    public AssetAssignment returnAsset(Long assignmentId) {

        AssetAssignment assignment =
                getAssignmentByIdOrThrow(assignmentId);

        if (assignment.getStatus() == AssignmentStatus.RETURNED) {
            throw new InvalidRequestStateException(
                    "Asset has already been returned.");
        }

        Asset asset = assignment.getAsset();
        Request request = assignment.getRequest();

        asset.setStatus(AssetStatus.AVAILABLE);
        assetRepository.save(asset);

        closeAssignment(assignment);

        markRequestCompleted(request);

        return assignmentRepository.save(assignment);
    }

    @Override
    @Transactional
    public AssetAssignment replaceAsset(
            Long requestId,
            Long replacementAssetId,
            String assignedBy,
            String comments) {

        Request request =
                getRequestByIdOrThrow(requestId);

        validateReplacementRequest(request);

        Employee employee = request.getEmployee();

        Asset oldAsset = request.getAsset();

        Asset newAsset =
                getAssetByIdOrThrow(replacementAssetId);

        validateAvailableAsset(newAsset);

        AssetAssignment oldAssignment =
                getActiveAssignmentByEmployeeOrThrow(
                        employee.getEmployeeId());

        closeAssignment(oldAssignment);
        assignmentRepository.save(oldAssignment);

        oldAsset.setStatus(AssetStatus.DAMAGED);
        assetRepository.save(oldAsset);

        newAsset.setStatus(AssetStatus.ASSIGNED);
        assetRepository.save(newAsset);

        AssetAssignment newAssignment = createAssignment(
                employee,
                newAsset,
                request,
                oldAssignment.getExpectedReturnDate(),
                assignedBy,
                comments);

        markRequestCompleted(request);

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

    private AssetAssignment getActiveAssignmentByEmployeeOrThrow(
            Long employeeId) {

        return assignmentRepository
                .findByEmployeeEmployeeIdAndStatus(
                        employeeId,
                        AssignmentStatus.ACTIVE)
                .orElseThrow(() ->
                        new ActiveAssignmentNotFoundException(employeeId));
    }

    // ==========================================================
    // Validation Helper Methods
    // ==========================================================

    private void validateApprovedRequest(Request request) {

        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new InvalidRequestStateException(
                    "Request is not approved.");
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

        validateApprovedRequest(request);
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

        LocalDate today = LocalDate.now();

        AssetAssignment assignment = new AssetAssignment();

        assignment.setEmployee(employee);
        assignment.setAsset(asset);
        assignment.setRequest(request);
        assignment.setAssignedDate(today);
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
        requestRepository.save(request);
    }
}