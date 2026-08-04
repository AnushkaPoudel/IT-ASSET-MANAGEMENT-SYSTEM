package org.app.itassetmanagementsystem.service;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.dto.response.EmployeeResponseDTO;
import org.app.itassetmanagementsystem.dto.response.ManagerDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.PendingApprovalDTO;
import org.app.itassetmanagementsystem.dto.response.RequestResponseDTO;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.exception.InvalidRequestStateException;
import org.app.itassetmanagementsystem.exception.RequestOwnershipException;
import org.app.itassetmanagementsystem.exception.UnauthorizedManagerException;
import org.app.itassetmanagementsystem.mapper.EmployeeMapper;
import org.app.itassetmanagementsystem.mapper.RequestMapper;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.app.itassetmanagementsystem.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ManagerServiceImpl implements ManagerService {

    private final EmployeeRepository employeeRepository;

    private final RequestRepository requestRepository;

    private final SecurityUtils securityUtils;

    private final EmployeeMapper employeeMapper;

    private final RequestMapper requestMapper;

    // ==========================================================
    // Dashboard
    // ==========================================================

    @Override
    @Transactional(readOnly = true)
    public ManagerDashboardDTO getDashboard() {

        Employee manager = getCurrentManager();

        Long managerId = manager.getEmployeeId();

        List<PendingApprovalDTO> pendingRequests =
                getPendingRequests();

        int totalTeamMembers =
                employeeRepository
                        .findByManagerEmployeeId(managerId)
                        .size();

        LocalDate today = LocalDate.now();

        LocalDateTime startOfDay =
                today.atStartOfDay();

        LocalDateTime endOfDay =
                today.plusDays(1).atStartOfDay();

        List<Request> todaysRequests =
                requestRepository
                        .findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
                                managerId,
                                startOfDay,
                                endOfDay);

        int approvedToday =
                (int) todaysRequests.stream()
                        .filter(request ->
                                request.getStatus() ==
                                        RequestStatus.PENDING_ADMIN)
                        .count();

        int rejectedToday =
                (int) todaysRequests.stream()
                        .filter(request ->
                                request.getStatus() ==
                                        RequestStatus.REJECTED)
                        .count();

        return ManagerDashboardDTO.builder()
                .managerId(managerId)
                .managerName(getEmployeeFullName(manager))
                .totalTeamMembers(totalTeamMembers)
                .pendingApprovalCount(pendingRequests.size())
                .approvedToday(approvedToday)
                .rejectedToday(rejectedToday)
                .pendingRequests(pendingRequests)
                .build();
    }

    // ==========================================================
    // Team
    // ==========================================================

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponseDTO> getTeam() {

        Employee manager = getCurrentManager();

        List<Employee> team =
                employeeRepository
                        .findByManagerEmployeeId(manager.getEmployeeId());

        return employeeMapper.toResponseDTOList(team);
    }

    // ==========================================================
    // Team Requests (history — every status, not just pending)
    // ==========================================================

    @Override
    @Transactional(readOnly = true)
    public List<RequestResponseDTO> getTeamRequests(RequestStatus status) {

        Employee manager = getCurrentManager();

        List<Request> requests = status != null
                ? requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                        manager.getEmployeeId(), status)
                : requestRepository.findByEmployeeManagerEmployeeId(
                        manager.getEmployeeId());

        return requestMapper.toResponseDTOList(requests);
    }

    // ==========================================================
    // Pending Requests
    // ==========================================================

    @Override
    @Transactional(readOnly = true)
    public List<PendingApprovalDTO> getPendingRequests() {

        Employee manager = getCurrentManager();

        List<Request> requests =
                requestRepository
                        .findByEmployeeManagerEmployeeIdAndStatus(
                                manager.getEmployeeId(),
                                RequestStatus.PENDING_MANAGER);

        return requests.stream()
                .map(this::mapToPendingApprovalDTO)
                .toList();
    }

    // ==========================================================
    // Approve
    // ==========================================================

    @Override
    public Request approveRequest(
            Long requestId,
            String managerComments) {

        Employee manager = getCurrentManager();

        Request request =
                getManagerRequestOrThrow(
                        manager.getEmployeeId(),
                        requestId);

        validatePendingManagerRequest(request);

        request.setStatus(RequestStatus.PENDING_ADMIN);

        request.setManagerComments(managerComments);

        request.setApprovedByManager(manager);

        LocalDateTime now = LocalDateTime.now();

        request.setApprovedAt(now);
        request.setUpdatedAt(now);

        return requestRepository.save(request);
    }

    // ==========================================================
    // Reject
    // ==========================================================

    @Override
    public Request rejectRequest(
            Long requestId,
            String managerComments) {

        Employee manager = getCurrentManager();

        Request request =
                getManagerRequestOrThrow(
                        manager.getEmployeeId(),
                        requestId);

        validatePendingManagerRequest(request);

        request.setStatus(RequestStatus.REJECTED);

        request.setManagerComments(managerComments);

        request.setApprovedByManager(manager);

        LocalDateTime now = LocalDateTime.now();

        request.setApprovedAt(now);
        request.setUpdatedAt(now);

        return requestRepository.save(request);
    }

    // ==========================================================
    // Private Helpers
    // ==========================================================

    private Employee getCurrentManager() {

        Employee manager =
                securityUtils.getCurrentEmployee();

        if (manager.getRole() != Role.MANAGER) {

            throw new UnauthorizedManagerException(
                    "Authenticated user is not a manager.");
        }

        return manager;
    }

    private PendingApprovalDTO mapToPendingApprovalDTO(
            Request request) {

        Employee employee = request.getEmployee();

        if (employee == null) {
            throw new InvalidRequestStateException(
                    "Request is not linked to an employee.");
        }

        return PendingApprovalDTO.builder()

                .requestId(request.getRequestId())

                .employeeId(employee.getEmployeeId())

                .employeeCode(employee.getEmployeeCode())

                .employeeName(getEmployeeFullName(employee))

                .department(employee.getDepartment())

                .assetId(
                        request.getAsset() != null
                                ? request.getAsset().getId()
                                : null)

                .assetCode(
                        request.getAsset() != null
                                ? request.getAsset().getAssetCode()
                                : null)

                .assetName(
                        request.getAsset() != null
                                ? request.getAsset().getAssetName()
                                : null)

                .requestType(request.getRequestType())

                .priority(request.getPriority())

                .reason(request.getReason())

                .requestedAt(request.getCreatedAt())

                .build();
    }

    private String getEmployeeFullName(Employee employee) {

        String firstName =
                employee.getFirstName() == null
                        ? ""
                        : employee.getFirstName();

        String lastName =
                employee.getLastName() == null
                        ? ""
                        : employee.getLastName();

        return (firstName + " " + lastName).trim();
    }

    private Request getManagerRequestOrThrow(
            Long managerId,
            Long requestId) {

        return requestRepository
                .findByRequestIdAndEmployeeManagerEmployeeId(
                        requestId,
                        managerId)
                .orElseThrow(() ->
                        new RequestOwnershipException(requestId));
    }

    private void validatePendingManagerRequest(
            Request request) {

        if (request.getStatus() != RequestStatus.PENDING_MANAGER) {

            throw new InvalidRequestStateException(
                    "Only requests pending manager approval can be processed.");
        }
    }
}