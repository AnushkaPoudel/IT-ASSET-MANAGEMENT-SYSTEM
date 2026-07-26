package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.AssignAssetRequest;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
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
import org.app.itassetmanagementsystem.enums.RequestType;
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
    public AssetAssignment assignAsset(AssignAssetRequest dto) {

        // Step 1 - Find Employee
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(dto.getEmployeeId()));

        // Step 2 - Find Asset
        Asset asset = assetRepository.findById(dto.getAssetId())
                .orElseThrow(() ->
                        new AssetNotFoundException(dto.getAssetId()));

        // Step 3 - Find Request
        Request request = requestRepository.findById(dto.getRequestId())
                .orElseThrow(() ->
                        new RequestNotFoundException(dto.getRequestId()));

        // Validation 1
        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new RuntimeException("Request is not approved.");
        }

        // Validation 2
        if (asset.getStatus() != AssetStatus.AVAILABLE) {
            throw new RuntimeException("Asset is already assigned.");
        }

        // Update Asset
        asset.setStatus(AssetStatus.ASSIGNED);
        assetRepository.save(asset);

        // Update Request
        request.setStatus(RequestStatus.COMPLETED);
        requestRepository.save(request);

        // Create Assignment
        AssetAssignment assignment = new AssetAssignment();

        assignment.setEmployee(employee);
        assignment.setAsset(asset);
        assignment.setRequest(request);

        assignment.setAssignedDate(LocalDate.now());
        assignment.setExpectedReturnDate(dto.getExpectedReturnDate());
        assignment.setStatus(AssignmentStatus.ACTIVE);
        assignment.setAssignedBy(dto.getAssignedBy());
        assignment.setComments(dto.getComments());

        return assignmentRepository.save(assignment);
    }

    @Override
    public List<AssetAssignment> getAssignmentsByEmployee(Long employeeId) {

        return assignmentRepository.findByEmployeeEmployeeId(employeeId);
    }

    @Override
    public List<AssetAssignment> getActiveAssignments() {

        return assignmentRepository.findByStatus(AssignmentStatus.ACTIVE);
    }

    @Override
    public List<AssetAssignment> getAssetHistory(Long assetId) {

        return assignmentRepository.findByAsset_Id(assetId);
    }


    @Override
    @Transactional
    public AssetAssignment returnAsset(Long assignmentId) {

        AssetAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() ->
                        new RuntimeException("Assignment not found"));

        if (assignment.getStatus() == AssignmentStatus.RETURNED) {
            throw new RuntimeException("Asset is already returned.");
        }

        Asset asset = assignment.getAsset();

        Request request = assignment.getRequest();

        asset.setStatus(AssetStatus.AVAILABLE);

        assignment.setStatus(AssignmentStatus.RETURNED);

        assignment.setReturnedDate(LocalDate.now());

        request.setStatus(RequestStatus.COMPLETED);

        assetRepository.save(asset);

        requestRepository.save(request);

        return assignmentRepository.save(assignment);


    }
    @Override
    @Transactional
    public AssetAssignment replaceAsset(
            Long requestId,
            Long replacementAssetId,
            String assignedBy,
            String comments) {

        // Step 1 - Find Replacement Request
        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException(requestId));

        if (request.getRequestType() != RequestType.REPLACEMENT) {
            throw new RuntimeException("This is not a replacement request.");
        }

        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new RuntimeException("Replacement request is not approved.");
        }

        Employee employee = request.getEmployee();

        Asset oldAsset = request.getAsset();

        // Step 2 - Find New Asset
        Asset newAsset = assetRepository.findById(replacementAssetId)
                .orElseThrow(() ->
                        new AssetNotFoundException(replacementAssetId));

        if (newAsset.getStatus() != AssetStatus.AVAILABLE) {
            throw new RuntimeException("Replacement asset is not available.");
        }

        // Step 3 - Find Active Assignment
        AssetAssignment oldAssignment =
                assignmentRepository.findByEmployeeEmployeeIdAndStatus(
                                employee.getEmployeeId(),
                                AssignmentStatus.ACTIVE)
                        .orElseThrow(() ->
                                new RuntimeException("No active assignment found."));

        // Step 4 - Close Old Assignment
        oldAssignment.setStatus(AssignmentStatus.RETURNED);
        oldAssignment.setReturnedDate(LocalDate.now());

        // Step 5 - Mark Old Asset Damaged
        oldAsset.setStatus(AssetStatus.DAMAGED);

        // Step 6 - Assign New Asset
        newAsset.setStatus(AssetStatus.ASSIGNED);

        // Step 7 - Create New Assignment
        AssetAssignment newAssignment = new AssetAssignment();

        newAssignment.setEmployee(employee);
        newAssignment.setAsset(newAsset);
        newAssignment.setRequest(request);

        newAssignment.setAssignedDate(LocalDate.now());
        newAssignment.setExpectedReturnDate(
                oldAssignment.getExpectedReturnDate());

        newAssignment.setStatus(AssignmentStatus.ACTIVE);
        newAssignment.setAssignedBy(assignedBy);
        newAssignment.setComments(comments);

        // Step 8 - Complete Request
        request.setStatus(RequestStatus.COMPLETED);

        // Save everything
        assignmentRepository.save(oldAssignment);
        assetRepository.save(oldAsset);
        assetRepository.save(newAsset);
        requestRepository.save(request);

        return assignmentRepository.save(newAssignment);
    }
}
