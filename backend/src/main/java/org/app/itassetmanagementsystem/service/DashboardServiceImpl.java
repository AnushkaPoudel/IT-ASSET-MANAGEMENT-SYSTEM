package org.app.itassetmanagementsystem.service;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.dto.response.ActiveAssignmentDTO;
import org.app.itassetmanagementsystem.dto.response.AdminDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.DamagedAssetDTO;
import org.app.itassetmanagementsystem.dto.response.EmployeeDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.RequestHistoryDTO;
import org.app.itassetmanagementsystem.dto.response.WarrantyReportDTO;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.app.itassetmanagementsystem.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final EmployeeRepository employeeRepository;

    private final AssetRepository assetRepository;

    private final RequestRepository requestRepository;

    private final HistoryService historyService;

    private final SecurityUtils securityUtils;

    @Override
    public EmployeeDashboardDTO getEmployeeDashboard() {

        Employee employee =
                securityUtils.getCurrentEmployee();

        Long employeeId =
                employee.getEmployeeId();

        List<ActiveAssignmentDTO> activeAssignments =
                historyService.getActiveAssignments()
                        .stream()
                        .filter(a ->
                                a.getEmployeeCode()
                                        .equals(employee.getEmployeeCode()))
                        .toList();

        List<RequestHistoryDTO> requests =
                historyService.getRequestHistory();

        long pendingRequests =
                requestRepository.countByEmployeeEmployeeIdAndStatus(
                        employeeId,
                        RequestStatus.PENDING_MANAGER)
                        +
                        requestRepository.countByEmployeeEmployeeIdAndStatus(
                                employeeId,
                                RequestStatus.PENDING_ADMIN);

        long completedRequests =
                requestRepository.countByEmployeeEmployeeIdAndStatus(
                        employeeId,
                        RequestStatus.COMPLETED);

        return EmployeeDashboardDTO.builder()

                .employeeId(employeeId)

                .employeeCode(employee.getEmployeeCode())

                .employeeName(
                        (employee.getFirstName() + " " +
                                (employee.getLastName() == null
                                        ? ""
                                        : employee.getLastName())).trim())

                .department(employee.getDepartment())

                .designation(employee.getDesignation())

                .activeAssetCount(activeAssignments.size())

                .pendingRequestCount((int) pendingRequests)

                .completedRequestCount((int) completedRequests)

                .activeAssignments(activeAssignments)

                .recentRequests(requests)

                .build();
    }

    @Override
    public AdminDashboardDTO getAdminDashboard() {

        List<WarrantyReportDTO> warrantyReport =
                historyService.getWarrantyReport();

        List<DamagedAssetDTO> damagedAssets =
                historyService.getDamagedAssets();

        return AdminDashboardDTO.builder()

                .totalEmployees(employeeRepository.count())

                .totalManagers(
                        employeeRepository.countByRole(Role.MANAGER))

                .totalAssets(assetRepository.count())

                .availableAssets(
                        assetRepository.countByStatus(
                                AssetStatus.AVAILABLE))

                .assignedAssets(
                        assetRepository.countByStatus(
                                AssetStatus.ASSIGNED))

                .damagedAssets(
                        assetRepository.countByStatus(
                                AssetStatus.DAMAGED))

                .underRepairAssets(
                        assetRepository.countByStatus(
                                AssetStatus.UNDER_REPAIR))

                .pendingManagerRequests(
                        requestRepository.countByStatus(
                                RequestStatus.PENDING_MANAGER))

                .pendingAdminRequests(
                        requestRepository.countByStatus(
                                RequestStatus.PENDING_ADMIN))

                .activeAssignments(
                        historyService
                                .getActiveAssignments()
                                .size())

                .warrantyReport(warrantyReport)

                .damagedAssetsList(damagedAssets)

                .build();
    }
}