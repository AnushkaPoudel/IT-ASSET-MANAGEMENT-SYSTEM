package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.ManagerDashboardDTO;
import org.app.itassetmanagementsystem.dto.response.PendingApprovalDTO;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.exception.UnauthorizedManagerException;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.app.itassetmanagementsystem.security.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagerServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private SecurityUtils securityUtils;

    @InjectMocks
    private ManagerServiceImpl managerService;

    private Employee manager;
    private Employee employee;
    private Request request;

    @BeforeEach
    void setUp() {

        manager = Employee.builder()
                .employeeId(1L)
                .employeeCode("MGR001")
                .firstName("Rahul")
                .lastName("Sharma")
                .role(Role.MANAGER)
                .department("IT")
                .build();

        employee = Employee.builder()
                .employeeId(2L)
                .employeeCode("EMP001")
                .firstName("Amit")
                .lastName("Kumar")
                .department("IT")
                .manager(manager)
                .build();

        request = Request.builder()
                .requestId(10L)
                .employee(employee)
                .status(RequestStatus.PENDING_MANAGER)
                .reason("Need Laptop")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(securityUtils.getCurrentEmployee())
                .thenReturn(manager);
    }

    @Test
    void shouldReturnDashboard() {

        

        when(employeeRepository.findByManagerEmployeeId(1L))
                .thenReturn(List.of(employee));

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(List.of(request));

        when(requestRepository.findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
                eq(1L),
                any(),
                any()))
                .thenReturn(Collections.emptyList());

        ManagerDashboardDTO dashboard =
                managerService.getDashboard();

        assertNotNull(dashboard);
        assertEquals(1L, dashboard.getManagerId());
    }

    @Test
    void shouldReturnPendingApprovalCount() {

        

        when(employeeRepository.findByManagerEmployeeId(1L))
                .thenReturn(List.of(employee));

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(List.of(request));

        when(requestRepository.findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
                eq(1L),
                any(),
                any()))
                .thenReturn(Collections.emptyList());

        ManagerDashboardDTO dashboard =
                managerService.getDashboard();

        assertEquals(1,
                dashboard.getPendingApprovalCount());
    }

    @Test
    void shouldReturnTotalTeamMembers() {

        

        when(employeeRepository.findByManagerEmployeeId(1L))
                .thenReturn(List.of(employee));

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(Collections.emptyList());

        when(requestRepository.findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
                eq(1L),
                any(),
                any()))
                .thenReturn(Collections.emptyList());

        ManagerDashboardDTO dashboard =
                managerService.getDashboard();

        assertEquals(1,
                dashboard.getTotalTeamMembers());
    }

    @Test
    void shouldReturnEmptyPendingRequests() {

        

        when(employeeRepository.findByManagerEmployeeId(1L))
                .thenReturn(Collections.emptyList());

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(Collections.emptyList());

        when(requestRepository.findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
                eq(1L),
                any(),
                any()))
                .thenReturn(Collections.emptyList());

        ManagerDashboardDTO dashboard =
                managerService.getDashboard();

        assertTrue(
                dashboard.getPendingRequests().isEmpty());
    }

    @Test
    void shouldThrowWhenManagerNotFound() {
        when(securityUtils.getCurrentEmployee())
        .thenThrow(
                new EmployeeNotFoundException(
                        "Authenticated employee not found."));

        assertThrows(
                EmployeeNotFoundException.class,
                () -> managerService.getDashboard());
    }

    @Test
    void shouldThrowWhenEmployeeIsNotManager() {

        employee.setRole(Role.EMPLOYEE);

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        assertThrows(
                UnauthorizedManagerException.class,
                () -> managerService.getDashboard());
    }

    @Test
    void shouldReturnPendingRequests() {

        

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(List.of(request));

        List<PendingApprovalDTO> list =
                managerService.getPendingRequests();

        assertEquals(1, list.size());
    }


    @Test
    void shouldReturnNoPendingRequests() {

        

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(Collections.emptyList());

        List<PendingApprovalDTO> list =
                managerService.getPendingRequests();

        assertTrue(list.isEmpty());
    }

    @Test
    void shouldApproveRequest() {

        

        when(requestRepository.findByRequestIdAndEmployeeManagerEmployeeId(10L, 1L))
                .thenReturn(Optional.of(request));

        when(requestRepository.save(any(Request.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Request approved =
                managerService.approveRequest(
                        10L,
                        "Approved");

        assertEquals(
                RequestStatus.PENDING_ADMIN,
                approved.getStatus());

        assertEquals(
                "Approved",
                approved.getManagerComments());

        assertEquals(
                manager,
                approved.getApprovedByManager());

        assertNotNull(
                approved.getApprovedAt());

        verify(requestRepository)
                .save(request);
    }

    @Test
    void shouldRejectRequest() {

        

        when(requestRepository.findByRequestIdAndEmployeeManagerEmployeeId(10L, 1L))
                .thenReturn(Optional.of(request));

        when(requestRepository.save(any(Request.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Request rejected =
                managerService.rejectRequest(
                        10L,
                        "Rejected");

        assertEquals(
                RequestStatus.REJECTED,
                rejected.getStatus());

        assertEquals(
                "Rejected",
                rejected.getManagerComments());

        assertEquals(
                manager,
                rejected.getApprovedByManager());

        assertNotNull(
                rejected.getApprovedAt());

        verify(requestRepository)
                .save(request);
    }

    @Test
    void shouldThrowWhenApproveManagerNotFound() {

        when(securityUtils.getCurrentEmployee())
                .thenThrow(
                        new EmployeeNotFoundException(
                                "Authenticated employee not found."));

        assertThrows(
                EmployeeNotFoundException.class,
                () -> managerService.approveRequest(
                        10L,
                        "Approved"));
    }

    @Test
    void shouldThrowWhenRejectManagerNotFound() {

        when(securityUtils.getCurrentEmployee())
        .thenThrow(
                new EmployeeNotFoundException(
                        "Authenticated employee not found."));

        

        assertThrows(
                EmployeeNotFoundException.class,
                () -> managerService.rejectRequest(
                        10L,
                        "Rejected"));
    }

    @Test
    void shouldThrowWhenApproveRequestNotOwnedByManager() {

        

        when(requestRepository.findByRequestIdAndEmployeeManagerEmployeeId(10L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                org.app.itassetmanagementsystem.exception.RequestOwnershipException.class,
                () -> managerService.approveRequest(
                        10L,
                        "Approved"));
    }

    @Test
    void shouldThrowWhenRejectRequestNotOwnedByManager() {

        

        when(requestRepository.findByRequestIdAndEmployeeManagerEmployeeId(10L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                org.app.itassetmanagementsystem.exception.RequestOwnershipException.class,
                () -> managerService.rejectRequest(
                        10L,
                        "Rejected"));
    }

    @Test
    void shouldThrowWhenApprovingAlreadyRejectedRequest() {

        request.setStatus(RequestStatus.REJECTED);

        

        when(requestRepository.findByRequestIdAndEmployeeManagerEmployeeId(10L, 1L))
                .thenReturn(Optional.of(request));

        assertThrows(
                org.app.itassetmanagementsystem.exception.InvalidRequestStateException.class,
                () -> managerService.approveRequest(
                        10L,
                        "Approved"));
    }

    @Test
    void shouldThrowWhenRejectingAlreadyApprovedRequest() {

        request.setStatus(RequestStatus.PENDING_ADMIN);

        

        when(requestRepository.findByRequestIdAndEmployeeManagerEmployeeId(10L, 1L))
                .thenReturn(Optional.of(request));

        assertThrows(
                org.app.itassetmanagementsystem.exception.InvalidRequestStateException.class,
                () -> managerService.rejectRequest(
                        10L,
                        "Rejected"));
    }

    @Test
    void shouldReturnApprovedTodayCount() {

        Request approvedToday = Request.builder()
                .status(RequestStatus.PENDING_ADMIN)
                .build();

        

        when(employeeRepository.findByManagerEmployeeId(1L))
                .thenReturn(List.of(employee));

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(Collections.emptyList());

        when(requestRepository.findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
                eq(1L),
                any(),
                any()))
                .thenReturn(List.of(approvedToday));

        ManagerDashboardDTO dto =
                managerService.getDashboard();

        assertEquals(
                1,
                dto.getApprovedToday());
    }

    @Test
    void shouldReturnRejectedTodayCount() {

        Request rejectedToday = Request.builder()
                .status(RequestStatus.REJECTED)
                .build();

        

        when(employeeRepository.findByManagerEmployeeId(1L))
                .thenReturn(List.of(employee));

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(Collections.emptyList());

        when(requestRepository.findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
                eq(1L),
                any(),
                any()))
                .thenReturn(List.of(rejectedToday));

        ManagerDashboardDTO dto =
                managerService.getDashboard();

        assertEquals(
                1,
                dto.getRejectedToday());
    }

    @Test
    void shouldVerifyDashboardRepositoryCalls() {

        

        when(employeeRepository.findByManagerEmployeeId(1L))
                .thenReturn(Collections.emptyList());

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(Collections.emptyList());

        when(requestRepository.findByEmployeeManagerEmployeeIdAndUpdatedAtBetween(
                eq(1L),
                any(),
                any()))
                .thenReturn(Collections.emptyList());

        managerService.getDashboard();

        verify(employeeRepository)
                .findByManagerEmployeeId(1L);

        verify(requestRepository)
                .findByEmployeeManagerEmployeeIdAndStatus(
                        1L,
                        RequestStatus.PENDING_MANAGER);
    }

    @Test
    void shouldVerifyPendingRequestsRepositoryCall() {

        

        when(requestRepository.findByEmployeeManagerEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(Collections.emptyList());

        managerService.getDashboard();

        verify(requestRepository)
                .findByEmployeeManagerEmployeeIdAndStatus(
                        1L,
                        RequestStatus.PENDING_MANAGER);
    }
}