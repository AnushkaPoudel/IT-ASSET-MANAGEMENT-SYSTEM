package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.AssetRepository;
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

    public AssetAssignmentServiceImpl(
            AssetAssignmentRepository assignmentRepository,
            AssetRepository assetRepository,
            RequestRepository requestRepository) {

        this.assignmentRepository = assignmentRepository;
        this.assetRepository = assetRepository;
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional
    public AssetAssignment assignAsset(AssetAssignment assignment) {

        // Step 1
        Asset asset = assetRepository.findById(
                        assignment.getAssetId())
                .orElseThrow(() ->
                        new AssetNotFoundException(
                                assignment.getAssetId()));

        // Step 2
        Request request = requestRepository.findById(
                        assignment.getRequestId())
                .orElseThrow(() ->
                        new RequestNotFoundException(
                                assignment.getRequestId()));

        // Step 3
        asset.setStatus(AssetStatus.ASSIGNED);

        assetRepository.save(asset);

        // Step 4
        request.setStatus(RequestStatus.COMPLETED);

        requestRepository.save(request);

        // Step 5
        assignment.setAssignedDate(LocalDate.now());

        assignment.setStatus(AssignmentStatus.ACTIVE);

        // Step 6
        return assignmentRepository.save(assignment);
    }

    @Override
    public List<AssetAssignment> getAssignmentsByEmployee(Long employeeId) {
        return assignmentRepository.findByEmployeeId(employeeId);
    }

    @Override
    public List<AssetAssignment> getActiveAssignments() {
        return assignmentRepository.findByStatus(AssignmentStatus.ACTIVE);
    }

    @Override
    public List<AssetAssignment> getAssetHistory(Long assetId) {
        return assignmentRepository.findByAssetId(assetId);
    }
}
