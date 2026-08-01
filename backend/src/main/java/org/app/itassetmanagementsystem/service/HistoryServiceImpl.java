package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.ActiveAssignmentDTO;
import org.app.itassetmanagementsystem.dto.response.AssetAllocationHistoryDTO;
import org.app.itassetmanagementsystem.dto.response.DamagedAssetDTO;
import org.app.itassetmanagementsystem.dto.response.EmployeeAssetHistoryDTO;
import org.app.itassetmanagementsystem.dto.response.RequestHistoryDTO;
import org.app.itassetmanagementsystem.dto.response.WarrantyReportDTO;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class HistoryServiceImpl implements HistoryService {

    private final AssetAssignmentRepository assignmentRepository;
    private final RequestRepository requestRepository;
    private final AssetRepository assetRepository;

    public HistoryServiceImpl(
            AssetAssignmentRepository assignmentRepository,
            RequestRepository requestRepository,
            AssetRepository assetRepository) {

        this.assignmentRepository = assignmentRepository;
        this.requestRepository = requestRepository;
        this.assetRepository = assetRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeAssetHistoryDTO> getEmployeeAssetHistory(Long employeeId) {

        List<AssetAssignment> assignments =
                assignmentRepository.findByEmployeeEmployeeId(employeeId);

        return assignments.stream()
                .map(assignment -> new EmployeeAssetHistoryDTO(
                        assignment.getAsset().getAssetCode(),
                        assignment.getAsset().getAssetName(),
                        assignment.getAsset().getCategory(),
                        assignment.getAssignedDate(),
                        assignment.getReturnedDate(),
                        assignment.getStatus().name()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetAllocationHistoryDTO> getAssetAllocationHistory(Long assetId) {

        List<AssetAssignment> assignments =
                assignmentRepository.findByAsset_Id(assetId);

        return assignments.stream()
                .map(assignment -> new AssetAllocationHistoryDTO(
                        assignment.getEmployee().getEmployeeCode(),
                        getEmployeeFullName(assignment.getEmployee()),
                        assignment.getEmployee().getDepartment(),
                        assignment.getAssignedDate(),
                        assignment.getReturnedDate(),
                        assignment.getStatus().name()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestHistoryDTO> getRequestHistory(Long employeeId) {

        return requestRepository.findByEmployeeEmployeeId(employeeId)
                .stream()
                .map(request -> new RequestHistoryDTO(
                        request.getRequestId(),
                        request.getRequestType().name(),
                        request.getAsset() != null ? request.getAsset().getAssetCode() : null,
                        request.getPriority() != null
                                ? request.getPriority().name()
                                : null,
                        request.getStatus().name(),
                        request.getReason(),
                        request.getCreatedAt(),
                        request.getUpdatedAt()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActiveAssignmentDTO> getActiveAssignments() {

        return assignmentRepository.findByStatus(AssignmentStatus.ACTIVE)
                .stream()
                .map(assignment -> new ActiveAssignmentDTO(
                        assignment.getAssignmentId(),
                        assignment.getEmployee().getEmployeeCode(),
                        getEmployeeFullName(assignment.getEmployee()),
                        assignment.getAsset().getAssetCode(),
                        assignment.getAsset().getAssetName(),
                        assignment.getAsset().getCategory(),
                        assignment.getAssignedDate(),
                        assignment.getExpectedReturnDate(),
                        assignment.getAssignedBy()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WarrantyReportDTO> getWarrantyReport() {

        return assetRepository.findAllByOrderByWarrantyExpiryAsc()
                .stream()
                .map(asset -> new WarrantyReportDTO(
                        asset.getAssetCode(),
                        asset.getAssetName(),
                        asset.getCategory(),
                        asset.getBrand(),
                        asset.getModel(),
                        asset.getPurchaseDate(),
                        asset.getWarrantyExpiry(),
                        asset.getStatus().name()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DamagedAssetDTO> getDamagedAssets() {

        return assetRepository.findByStatus(AssetStatus.DAMAGED)
                .stream()
                .map(asset -> new DamagedAssetDTO(
                        asset.getAssetCode(),
                        asset.getAssetName(),
                        asset.getCategory(),
                        asset.getBrand(),
                        asset.getModel(),
                        asset.getLocation(),
                        asset.getAssetCondition(),
                        asset.getStatus().name()
                ))
                .toList();
    }

    private String getEmployeeFullName(Employee employee) {

        String first =
                employee.getFirstName() == null
                        ? ""
                        : employee.getFirstName();

        String last =
                employee.getLastName() == null
                        ? ""
                        : employee.getLastName();

        return (first + " " + last).trim();
    }
}