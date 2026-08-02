package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.*;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.app.itassetmanagementsystem.security.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private HistoryService historyService;

    @Mock
    private SecurityUtils securityUtils;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    private Employee employee;

    private ActiveAssignmentDTO assignment;

    private RequestHistoryDTO requestHistory;

    @BeforeEach
    void setUp() {

        employee = Employee.builder()
                .employeeId(1L)
                .employeeCode("EMP001")
                .firstName("Amit")
                .lastName("Kumar")
                .department("IT")
                .designation("Software Engineer")
                .role(Role.EMPLOYEE)
                .build();

        assignment = new ActiveAssignmentDTO(
                1L,
                "EMP001",
                "Amit Kumar",
                "AST001",
                "Dell Latitude",
                null,
                null,
                null,
                "Admin"
        );

        requestHistory = new RequestHistoryDTO(
                10L,
                null,
                "AST001",
                null,
                RequestStatus.PENDING_MANAGER,
                "Need Laptop",
                null,
                null
        );

    }

    // ==========================================================
    // Employee Dashboard
    // ==========================================================

    @Test
    void shouldReturnEmployeeDashboard() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(historyService.getActiveAssignments())
                .thenReturn(List.of(assignment));

        when(historyService.getRequestHistory())
                .thenReturn(List.of(requestHistory));

        when(requestRepository.countByEmployeeEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_MANAGER))
                .thenReturn(1L);

        when(requestRepository.countByEmployeeEmployeeIdAndStatus(
                1L,
                RequestStatus.PENDING_ADMIN))
                .thenReturn(1L);

        when(requestRepository.countByEmployeeEmployeeIdAndStatus(
                1L,
                RequestStatus.COMPLETED))
                .thenReturn(3L);

        EmployeeDashboardDTO dto =
                dashboardService.getEmployeeDashboard();

        assertNotNull(dto);

        assertEquals(1L,
                dto.getEmployeeId());

        assertEquals("EMP001",
                dto.getEmployeeCode());

        assertEquals("Amit Kumar",
                dto.getEmployeeName());

        assertEquals(1,
                dto.getActiveAssetCount());

        assertEquals(2,
                dto.getPendingRequestCount());

        assertEquals(3,
                dto.getCompletedRequestCount());

        assertEquals(1,
                dto.getActiveAssignments().size());

        assertEquals(1,
                dto.getRecentRequests().size());
    }

    @Test
    void shouldReturnDashboardWithNoAssignments() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(historyService.getActiveAssignments())
                .thenReturn(Collections.emptyList());

        when(historyService.getRequestHistory())
                .thenReturn(Collections.emptyList());

        when(requestRepository.countByEmployeeEmployeeIdAndStatus(
                anyLong(),
                any()))
                .thenReturn(0L);

        EmployeeDashboardDTO dto =
                dashboardService.getEmployeeDashboard();

        assertEquals(0,
                dto.getActiveAssetCount());

        assertTrue(dto.getActiveAssignments().isEmpty());

        assertTrue(dto.getRecentRequests().isEmpty());

        assertEquals(0,
                dto.getPendingRequestCount());

        assertEquals(0,
                dto.getCompletedRequestCount());
    }

    @Test
    void shouldReturnEmployeeDashboardWithOnlyFirstName() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        employee.setLastName(null);

        when(historyService.getActiveAssignments())
                .thenReturn(Collections.emptyList());

        when(historyService.getRequestHistory())
                .thenReturn(Collections.emptyList());

        when(requestRepository.countByEmployeeEmployeeIdAndStatus(
                anyLong(),
                any()))
                .thenReturn(0L);

        EmployeeDashboardDTO dto =
                dashboardService.getEmployeeDashboard();

        assertEquals("Amit",
                dto.getEmployeeName());
    }

    @Test
    void shouldCallSecurityUtilsForEmployeeDashboard() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(historyService.getActiveAssignments())
                .thenReturn(Collections.emptyList());

        when(historyService.getRequestHistory())
                .thenReturn(Collections.emptyList());

        when(requestRepository.countByEmployeeEmployeeIdAndStatus(
                anyLong(),
                any()))
                .thenReturn(0L);

        dashboardService.getEmployeeDashboard();

        verify(securityUtils)
                .getCurrentEmployee();
    }

    @Test
    void shouldThrowWhenAuthenticatedEmployeeNotFound() {

        when(securityUtils.getCurrentEmployee())
                .thenThrow(
                        new EmployeeNotFoundException(
                                "Authenticated employee not found."));

        assertThrows(
                EmployeeNotFoundException.class,
                () -> dashboardService.getEmployeeDashboard());
    }

    // ==========================================================
    // Admin Dashboard
    // ==========================================================

    @Test
    void shouldReturnAdminDashboard() {

        WarrantyReportDTO warranty =
                mock(WarrantyReportDTO.class);

        DamagedAssetDTO damaged =
                mock(DamagedAssetDTO.class);

        when(historyService.getWarrantyReport())
                .thenReturn(List.of(warranty));

        when(historyService.getDamagedAssets())
                .thenReturn(List.of(damaged));

        when(historyService.getActiveAssignments())
                .thenReturn(List.of(assignment));

        when(employeeRepository.count())
                .thenReturn(25L);

        when(employeeRepository.countByRole(Role.MANAGER))
                .thenReturn(3L);

        when(assetRepository.count())
                .thenReturn(40L);

        when(assetRepository.countByStatus(AssetStatus.AVAILABLE))
                .thenReturn(20L);

        when(assetRepository.countByStatus(AssetStatus.ASSIGNED))
                .thenReturn(15L);

        when(assetRepository.countByStatus(AssetStatus.DAMAGED))
                .thenReturn(3L);

        when(assetRepository.countByStatus(AssetStatus.UNDER_REPAIR))
                .thenReturn(2L);

        when(requestRepository.countByStatus(
                RequestStatus.PENDING_MANAGER))
                .thenReturn(4L);

        when(requestRepository.countByStatus(
                RequestStatus.PENDING_ADMIN))
                .thenReturn(2L);

        AdminDashboardDTO dto =
                dashboardService.getAdminDashboard();

        assertNotNull(dto);

        assertEquals(25L,
                dto.getTotalEmployees());

        assertEquals(3L,
                dto.getTotalManagers());

        assertEquals(40L,
                dto.getTotalAssets());

        assertEquals(20L,
                dto.getAvailableAssets());

        assertEquals(15L,
                dto.getAssignedAssets());

        assertEquals(3L,
                dto.getDamagedAssets());

        assertEquals(2L,
                dto.getUnderRepairAssets());

        assertEquals(4L,
                dto.getPendingManagerRequests());

        assertEquals(2L,
                dto.getPendingAdminRequests());

        assertEquals(1,
                dto.getActiveAssignments());

        assertEquals(1,
                dto.getWarrantyReport().size());

        assertEquals(1,
                dto.getDamagedAssetsList().size());
    }

    @Test
    void shouldReturnEmptyAdminDashboardLists() {

        when(historyService.getWarrantyReport())
                .thenReturn(Collections.emptyList());

        when(historyService.getDamagedAssets())
                .thenReturn(Collections.emptyList());

        when(historyService.getActiveAssignments())
                .thenReturn(Collections.emptyList());

        when(employeeRepository.count())
                .thenReturn(0L);

        when(employeeRepository.countByRole(Role.MANAGER))
                .thenReturn(0L);

        when(assetRepository.count())
                .thenReturn(0L);

        when(assetRepository.countByStatus(any(AssetStatus.class)))
                .thenReturn(0L);

        when(requestRepository.countByStatus(any(RequestStatus.class)))
                .thenReturn(0L);

        AdminDashboardDTO dto =
                dashboardService.getAdminDashboard();

        assertEquals(0,
                dto.getTotalEmployees());

        assertEquals(0,
                dto.getTotalAssets());

        assertEquals(0,
                dto.getActiveAssignments());

        assertTrue(
                dto.getWarrantyReport().isEmpty());

        assertTrue(
                dto.getDamagedAssetsList().isEmpty());
    }

    @Test
    void shouldVerifyAdminDashboardRepositoryCalls() {

        when(historyService.getWarrantyReport())
                .thenReturn(Collections.emptyList());

        when(historyService.getDamagedAssets())
                .thenReturn(Collections.emptyList());

        when(historyService.getActiveAssignments())
                .thenReturn(Collections.emptyList());

        when(employeeRepository.count())
                .thenReturn(0L);

        when(employeeRepository.countByRole(Role.MANAGER))
                .thenReturn(0L);

        when(assetRepository.count())
                .thenReturn(0L);

        when(assetRepository.countByStatus(any(AssetStatus.class)))
                .thenReturn(0L);

        when(requestRepository.countByStatus(any(RequestStatus.class)))
                .thenReturn(0L);

        dashboardService.getAdminDashboard();

        verify(employeeRepository).count();

        verify(employeeRepository)
                .countByRole(Role.MANAGER);

        verify(assetRepository).count();

        verify(assetRepository)
                .countByStatus(AssetStatus.AVAILABLE);

        verify(assetRepository)
                .countByStatus(AssetStatus.ASSIGNED);

        verify(assetRepository)
                .countByStatus(AssetStatus.DAMAGED);

        verify(assetRepository)
                .countByStatus(AssetStatus.UNDER_REPAIR);

        verify(requestRepository)
                .countByStatus(RequestStatus.PENDING_MANAGER);

        verify(requestRepository)
                .countByStatus(RequestStatus.PENDING_ADMIN);

        verify(historyService)
                .getWarrantyReport();

        verify(historyService)
                .getDamagedAssets();

        verify(historyService)
                .getActiveAssignments();
    }

    @Test
    void shouldFilterOnlyAuthenticatedEmployeesAssignments() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        ActiveAssignmentDTO anotherAssignment =
                new ActiveAssignmentDTO(
                        2L,
                        "EMP999",
                        "Someone Else",
                        "AST999",
                        "MacBook",
                        null,
                        null,
                        null,
                        "Admin"
                );

        when(historyService.getActiveAssignments())
                .thenReturn(List.of(
                        assignment,
                        anotherAssignment));

        when(historyService.getRequestHistory())
                .thenReturn(Collections.emptyList());

        when(requestRepository.countByEmployeeEmployeeIdAndStatus(
                anyLong(),
                any(RequestStatus.class)))
                .thenReturn(0L);

        EmployeeDashboardDTO dto =
                dashboardService.getEmployeeDashboard();

        assertEquals(1,
                dto.getActiveAssignments().size());

        assertEquals(
                "EMP001",
                dto.getActiveAssignments()
                        .get(0)
                        .getEmployeeCode());
    }

    @Test
    void shouldVerifyHistoryServiceCallsForEmployeeDashboard() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(historyService.getActiveAssignments())
                .thenReturn(Collections.emptyList());

        when(historyService.getRequestHistory())
                .thenReturn(Collections.emptyList());

        when(requestRepository.countByEmployeeEmployeeIdAndStatus(
                anyLong(),
                any(RequestStatus.class)))
                .thenReturn(0L);

        dashboardService.getEmployeeDashboard();

        verify(historyService)
                .getActiveAssignments();

        verify(historyService)
                .getRequestHistory();
    }



}