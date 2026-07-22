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

        return assignmentRepository.findByAssetAssetId(assetId);
    }
}