package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.response.*;
import org.app.itassetmanagementsystem.enums.*;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.app.itassetmanagementsystem.security.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

    @Mock
    private AssetAssignmentRepository assignmentRepository;

    @Mock
    private SecurityUtils securityUtils;

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private HistoryServiceImpl historyService;

    private Employee employee;
    private Asset asset;
    private AssetAssignment assignment;
    private Request request;

    @BeforeEach
    void setUp() {

        employee = Employee.builder()
                .employeeId(1L)
                .employeeCode("EMP001")
                .firstName("Amit")
                .lastName("Kumar")
                .department("IT")
                .build();

        asset = Asset.builder()
                .id(10L)
                .assetCode("AST001")
                .assetName("Dell Latitude")
                .category(AssetCategory.LAPTOP)
                .brand("Dell")
                .model("5440")
                .purchaseDate(LocalDate.now())
                .warrantyExpiry(LocalDate.now().plusYears(3))
                .status(AssetStatus.ASSIGNED)
                .location("Bangalore")
                .assetCondition("Excellent")
                .build();

        assignment = AssetAssignment.builder()
                .assignmentId(100L)
                .employee(employee)
                .asset(asset)
                .assignedDate(LocalDate.now())
                .expectedReturnDate(LocalDate.now().plusYears(2))
                .returnedDate(null)
                .status(AssignmentStatus.ACTIVE)
                .assignedBy("Admin")
                .build();

        request = Request.builder()
                .requestId(500L)
                .employee(employee)
                .asset(asset)
                .requestType(RequestType.REPAIR)
                .priority(Priority.HIGH)
                .status(RequestStatus.COMPLETED)
                .reason("Screen damaged")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

    }

    // ==========================================================
    // Employee Asset History
    // ==========================================================

    @Test
    void shouldReturnEmployeeAssetHistory() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(assignmentRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of(assignment));

        List<EmployeeAssetHistoryDTO> result =
                historyService.getEmployeeAssetHistory();

        assertEquals(1, result.size());

        assertEquals(
                "AST001",
                result.get(0).getAssetCode());
    }

    @Test
    void shouldReturnEmptyEmployeeAssetHistory() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(assignmentRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of());

        assertTrue(
                historyService.getEmployeeAssetHistory().isEmpty());
    }

    // ==========================================================
    // Asset Allocation History
    // ==========================================================

    @Test
    void shouldReturnAssetAllocationHistory() {

        when(assignmentRepository.findByAsset_Id(10L))
                .thenReturn(List.of(assignment));

        List<AssetAllocationHistoryDTO> result =
                historyService.getAssetAllocationHistory(10L);

        assertEquals(1, result.size());

        assertEquals(
                "EMP001",
                result.get(0).getEmployeeCode());

        assertEquals(
                "Amit Kumar",
                result.get(0).getEmployeeName());
    }

    @Test
    void shouldReturnAllocationHistoryWithOnlyFirstName() {

        employee.setLastName(null);

        when(assignmentRepository.findByAsset_Id(10L))
                .thenReturn(List.of(assignment));

        List<AssetAllocationHistoryDTO> result =
                historyService.getAssetAllocationHistory(10L);

        assertEquals(
                "Amit",
                result.get(0).getEmployeeName());
    }

    @Test
    void shouldReturnEmptyAssetAllocationHistory() {

        when(assignmentRepository.findByAsset_Id(10L))
                .thenReturn(List.of());

        assertTrue(
                historyService.getAssetAllocationHistory(10L).isEmpty());
    }

    // ==========================================================
    // Request History
    // ==========================================================

    @Test
    void shouldReturnRequestHistory() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(requestRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of(request));

        List<RequestHistoryDTO> result =
                historyService.getRequestHistory();

        assertEquals(1, result.size());

        assertEquals(
                RequestType.REPAIR,
                result.get(0).getRequestType());
    }

    @Test
    void shouldHandleNullAssetInRequestHistory() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        request.setAsset(null);

        when(requestRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of(request));

        List<RequestHistoryDTO> result =
                historyService.getRequestHistory();

        assertNull(
                result.get(0).getAssetCode());
    }

    @Test
    void shouldHandleNullPriorityInRequestHistory() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        request.setPriority(null);

        when(requestRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of(request));

        List<RequestHistoryDTO> result =
                historyService.getRequestHistory();

        assertNull(
                result.get(0).getPriority());
    }

    @Test
    void shouldReturnEmptyRequestHistory() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(requestRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of());

        assertTrue(
                historyService.getRequestHistory().isEmpty());
    }

    // ==========================================================
    // Active Assignments
    // ==========================================================

    @Test
    void shouldReturnActiveAssignments() {

        when(assignmentRepository.findByStatus(AssignmentStatus.ACTIVE))
                .thenReturn(List.of(assignment));

        List<ActiveAssignmentDTO> result =
                historyService.getActiveAssignments();

        assertEquals(1, result.size());

        assertEquals(
                "AST001",
                result.get(0).getAssetCode());
    }

    @Test
    void shouldReturnNoActiveAssignments() {

        when(assignmentRepository.findByStatus(AssignmentStatus.ACTIVE))
                .thenReturn(List.of());

        assertTrue(
                historyService.getActiveAssignments().isEmpty());
    }

    // ==========================================================
    // Warranty Report
    // ==========================================================

    @Test
    void shouldReturnWarrantyReport() {

        when(assetRepository.findAllByOrderByWarrantyExpiryAsc())
                .thenReturn(List.of(asset));

        List<WarrantyReportDTO> result =
                historyService.getWarrantyReport();

        assertEquals(1, result.size());

        assertEquals(
                "AST001",
                result.get(0).getAssetCode());
    }

    @Test
    void shouldReturnEmptyWarrantyReport() {

        when(assetRepository.findAllByOrderByWarrantyExpiryAsc())
                .thenReturn(List.of());

        assertTrue(
                historyService.getWarrantyReport().isEmpty());
    }

    // ==========================================================
    // Damaged Assets
    // ==========================================================

    @Test
    void shouldReturnDamagedAssets() {

        asset.setStatus(AssetStatus.DAMAGED);

        when(assetRepository.findByStatus(AssetStatus.DAMAGED))
                .thenReturn(List.of(asset));

        List<DamagedAssetDTO> result =
                historyService.getDamagedAssets();

        assertEquals(1, result.size());

        assertEquals(
                AssetStatus.DAMAGED,
                result.get(0).getStatus());
    }

    @Test
    void shouldReturnNoDamagedAssets() {

        when(assetRepository.findByStatus(AssetStatus.DAMAGED))
                .thenReturn(List.of());

        assertTrue(
                historyService.getDamagedAssets().isEmpty());
    }

    // ==========================================================
    // Repository Verification
    // ==========================================================

    @Test
    void shouldCallAssignmentRepositoryForEmployeeHistory() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(assignmentRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of());

        historyService.getEmployeeAssetHistory();

        verify(assignmentRepository)
                .findByEmployeeEmployeeId(1L);
    }

    @Test
    void shouldCallRequestRepositoryForRequestHistory() {

        when(securityUtils.getCurrentEmployee())
                .thenReturn(employee);

        when(requestRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of());

        historyService.getRequestHistory();

        verify(requestRepository)
                .findByEmployeeEmployeeId(1L);
    }

    @Test
    void shouldCallAssetRepositoryForWarrantyReport() {

        when(assetRepository.findAllByOrderByWarrantyExpiryAsc())
                .thenReturn(List.of());

        historyService.getWarrantyReport();

        verify(assetRepository)
                .findAllByOrderByWarrantyExpiryAsc();
    }
}