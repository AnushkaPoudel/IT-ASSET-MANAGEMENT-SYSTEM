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
    public List<EmployeeAssetHistoryDTO> getEmployeeAssetHistory(Long employeeId) {

        List<AssetAssignment> assignments =
                assignmentRepository.findByEmployeeEmployeeId(employeeId);

        return assignments.stream()
                .map(a -> new EmployeeAssetHistoryDTO(
                        a.getAsset().getAssetCode(),
                        a.getAsset().getAssetName(),
                        a.getAsset().getCategory(),
                        a.getAssignedDate(),
                        a.getReturnedDate(),
                        a.getStatus().name()
                ))
                .toList();
    }

    @Override
    public List<AssetAllocationHistoryDTO> getAssetAllocationHistory(Long assetId) {

        List<AssetAssignment> assignments =
                assignmentRepository.findByAsset_Id(assetId);

        return assignments.stream()
                .map(a -> new AssetAllocationHistoryDTO(
                        a.getEmployee().getEmployeeCode(),
                        getEmployeeFullName(a.getEmployee()),
                        a.getEmployee().getDepartment(),
                        a.getAssignedDate(),
                        a.getReturnedDate(),
                        a.getStatus().name()
                ))
                .toList();
    }

    @Override
    public List<RequestHistoryDTO> getRequestHistory(Long employeeId) {

        return requestRepository.findByEmployeeEmployeeId(employeeId)
                .stream()
                .map(r -> new RequestHistoryDTO(
                        r.getRequestId(),
                        r.getRequestType().name(),
                        r.getAsset() != null ? r.getAsset().getAssetCode() : null,
                        r.getPriority().name(),
                        r.getStatus().name(),
                        r.getReason(),
                        r.getCreatedAt(),
                        r.getUpdatedAt()
                ))
                .toList();
    }

    @Override
    public List<ActiveAssignmentDTO> getActiveAssignments() {

        return assignmentRepository.findByStatus(AssignmentStatus.ACTIVE)
                .stream()
                .map(a -> new ActiveAssignmentDTO(
                        a.getAssignmentId(),
                        a.getEmployee().getEmployeeCode(),
                        getEmployeeFullName(a.getEmployee()),
                        a.getAsset().getAssetCode(),
                        a.getAsset().getAssetName(),
                        a.getAsset().getCategory(),
                        a.getAssignedDate(),
                        a.getExpectedReturnDate(),
                        a.getAssignedBy()
                ))
                .toList();
    }

    @Override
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
        return employee.getFirstName() + " " + employee.getLastName();
    }
}