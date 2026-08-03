package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.NewAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.enums.*;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.exception.InvalidRequestStateException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {
    @Mock
    private AssetAssignmentRepository assignmentRepository;
    @Mock
    private RequestRepository requestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private RequestServiceImpl requestService;

    private Employee employee;
    private Asset asset;

    @BeforeEach
    void setUp() {

        employee = Employee.builder()
                .employeeId(1L)
                .employeeCode("EMP001")
                .firstName("Amit")
                .role(Role.EMPLOYEE)
                .status(EmployeeStatus.ACTIVE)
                .build();

        asset = Asset.builder()
                .id(10L)
                .assetCode("AST001")
                .category(AssetCategory.LAPTOP)
                .status(AssetStatus.ASSIGNED)
                .build();
    }

    // ==========================================================
    // New Asset Request
    // ==========================================================

    @Test
    void shouldRaiseNewAssetRequest() {

        NewAssetRequestDTO dto =
                NewAssetRequestDTO.builder()
                        .employeeId(1L)
                        .requestedCategory(AssetCategory.LAPTOP)
                        .priority(Priority.HIGH)
                        .reason("Need laptop")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(requestRepository.save(any(Request.class)))
                .thenAnswer(i -> i.getArgument(0));

        Request result =
                requestService.raiseNewAssetRequest(dto);

        assertEquals(RequestType.NEW_ASSET,
                result.getRequestType());

        assertEquals(RequestStatus.PENDING_MANAGER,
                result.getStatus());

        assertEquals(employee,
                result.getEmployee());

        assertNotNull(result.getCreatedAt());

        verify(requestRepository).save(any(Request.class));
    }

    @Test
    void shouldThrowWhenEmployeeMissingForNewRequest() {

        NewAssetRequestDTO dto =
                NewAssetRequestDTO.builder()
                        .employeeId(99L)
                        .requestedCategory(AssetCategory.LAPTOP)
                        .priority(Priority.HIGH)
                        .reason("Need Laptop")
                        .build();

        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> requestService.raiseNewAssetRequest(dto));

        verify(requestRepository, never())
                .save(any());
    }

    @Test
    void shouldPersistRequestedCategory() {

        NewAssetRequestDTO dto =
                NewAssetRequestDTO.builder()
                        .employeeId(1L)
                        .requestedCategory(AssetCategory.MONITOR)
                        .priority(Priority.MEDIUM)
                        .reason("Need Monitor")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Request result =
                requestService.raiseNewAssetRequest(dto);

        assertEquals(
                AssetCategory.MONITOR,
                result.getRequestedCategory());
    }

    @Test
    void shouldPersistPriority() {

        NewAssetRequestDTO dto =
                NewAssetRequestDTO.builder()
                        .employeeId(1L)
                        .requestedCategory(AssetCategory.LAPTOP)
                        .priority(Priority.LOW)
                        .reason("Need Laptop")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Request result =
                requestService.raiseNewAssetRequest(dto);

        assertEquals(Priority.LOW,
                result.getPriority());
    }

    @Test
    void shouldPersistReason() {

        String reason =
                "Need Laptop Immediately";

        NewAssetRequestDTO dto =
                NewAssetRequestDTO.builder()
                        .employeeId(1L)
                        .requestedCategory(AssetCategory.LAPTOP)
                        .priority(Priority.HIGH)
                        .reason(reason)
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Request result =
                requestService.raiseNewAssetRequest(dto);

        assertEquals(reason,
                result.getReason());
    }

    @Test
    void shouldSetAuditFields() {

        NewAssetRequestDTO dto =
                NewAssetRequestDTO.builder()
                        .employeeId(1L)
                        .requestedCategory(AssetCategory.LAPTOP)
                        .priority(Priority.HIGH)
                        .reason("Need Laptop")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Request request =
                requestService.raiseNewAssetRequest(dto);

        assertNotNull(request.getCreatedAt());

        assertNotNull(request.getUpdatedAt());
    }

    // ==========================================================
    // Pending Requests
    // ==========================================================

    @Test
    void shouldReturnPendingRequests() {

        when(requestRepository.findByStatus(
                RequestStatus.PENDING_ADMIN))
                .thenReturn(List.of(new Request()));

        List<Request> result =
                requestService.getPendingRequests();

        assertEquals(1,
                result.size());
    }

    @Test
    void shouldReturnEmptyPendingRequests() {

        when(requestRepository.findByStatus(
                RequestStatus.PENDING_ADMIN))
                .thenReturn(List.of());

        assertTrue(
                requestService
                        .getPendingRequests()
                        .isEmpty());
    }

    // ==========================================================
    // Get Request
    // ==========================================================

    @Test
    void shouldGetRequestById() {

        Request request =
                new Request();

        when(requestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        assertEquals(
                request,
                requestService.getRequestById(1L));
    }

    @Test
    void shouldThrowWhenRequestMissing() {

        when(requestRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RequestNotFoundException.class,
                () -> requestService.getRequestById(99L));
    }

    // ==========================================================
    // Approve Return
    // ==========================================================

    @Test
    void shouldApproveReturnRequest() {

        Request request =
                new Request();

        request.setStatus(
                RequestStatus.PENDING_ADMIN);

        when(requestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Request result =
                requestService.approveReturnRequest(1L);

        assertEquals(
                RequestStatus.APPROVED,
                result.getStatus());
    }

    @Test
    void shouldRejectApproveReturnWhenAlreadyApproved() {

        Request request =
                new Request();

        request.setStatus(
                RequestStatus.APPROVED);

        when(requestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.approveReturnRequest(1L));
    }

    @Test
    void shouldThrowApproveReturnWhenRequestMissing() {

        when(requestRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RequestNotFoundException.class,
                () -> requestService.approveReturnRequest(99L));
    }

    @Test
    void shouldUpdateTimestampWhenApprovingReturn() {

        Request request =
                new Request();

        request.setStatus(
                RequestStatus.PENDING_ADMIN);

        when(requestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Request updated =
                requestService.approveReturnRequest(1L);

        assertNotNull(updated.getUpdatedAt());
    }

    @Test
    void shouldSaveApprovedReturnRequest() {

        Request request =
                new Request();

        request.setStatus(
                RequestStatus.PENDING_ADMIN);

        when(requestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        requestService.approveReturnRequest(1L);

        verify(requestRepository)
                .save(any(Request.class));
    }
    // ==========================================================
// Return Request
// ==========================================================

    @Test
    void shouldRaiseReturnRequest() {


        ReturnRequestDTO dto =
                ReturnRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .reason("Leaving company")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.existsByAsset_IdAndStatusIn(
                eq(10L),
                anyList()))
                .thenReturn(false);

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));


        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        asset.getId(),
                        employee.getEmployeeId(),
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(mock(AssetAssignment.class)));

        Request request =
                requestService.raiseReturnRequest(dto);

        assertEquals(
                RequestType.RETURN,
                request.getRequestType());

        assertEquals(
                RequestStatus.PENDING_MANAGER,
                request.getStatus());
    }

    @Test
    void shouldThrowWhenReturnAssetNotFound() {

        ReturnRequestDTO dto =
                ReturnRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(99L)
                        .reason("Leaving")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                AssetNotFoundException.class,
                () -> requestService.raiseReturnRequest(dto));
    }

    @Test
    void shouldThrowWhenReturnEmployeeMissing() {

        ReturnRequestDTO dto =
                ReturnRequestDTO.builder()
                        .employeeId(99L)
                        .assetId(10L)
                        .reason("Leaving")
                        .build();

        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> requestService.raiseReturnRequest(dto));
    }

    @Test
    void shouldRejectReturnWhenAssetNotAssigned() {

        asset.setStatus(AssetStatus.AVAILABLE);

        ReturnRequestDTO dto =
                ReturnRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .reason("Leaving")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseReturnRequest(dto));
    }

    @Test
    void shouldRejectReturnWhenActiveRequestExists() {

        ReturnRequestDTO dto =
                ReturnRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .reason("Leaving")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.existsByAsset_IdAndStatusIn(
                eq(10L),
                anyList()))
                .thenReturn(true);

        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        asset.getId(),
                        employee.getEmployeeId(),
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(mock(AssetAssignment.class)));

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseReturnRequest(dto));
    }

// ==========================================================
// Repair Request
// ==========================================================

    @Test
    void shouldRaiseRepairRequest() {

        RepairRequestDTO dto =
                RepairRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .priority(Priority.HIGH)
                        .reason("Screen Broken")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.existsByAsset_IdAndStatusIn(
                eq(10L),
                anyList()))
                .thenReturn(false);

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        asset.getId(),
                        employee.getEmployeeId(),
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(mock(AssetAssignment.class)));

        Request request =
                requestService.raiseRepairRequest(dto);

        assertEquals(
                RequestType.REPAIR,
                request.getRequestType());

        assertEquals(
                Priority.HIGH,
                request.getPriority());
    }

    @Test
    void shouldRejectRepairWhenAssetAvailable() {

        asset.setStatus(AssetStatus.AVAILABLE);

        RepairRequestDTO dto =
                RepairRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .priority(Priority.HIGH)
                        .reason("Repair")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseRepairRequest(dto));
    }

    @Test
    void shouldRejectRepairWhenDuplicateExists() {

        RepairRequestDTO dto =
                RepairRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .priority(Priority.HIGH)
                        .reason("Repair")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.existsByAsset_IdAndStatusIn(
                eq(10L),
                anyList()))
                .thenReturn(true);

        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        asset.getId(),
                        employee.getEmployeeId(),
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(mock(AssetAssignment.class)));

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseRepairRequest(dto));
    }

// ==========================================================
// Replacement Request
// ==========================================================

    @Test
    void shouldRaiseReplacementRequest() {

        ReplacementRequestDTO dto =
                ReplacementRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .priority(Priority.HIGH)
                        .reason("Replace")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.existsByAsset_IdAndStatusIn(
                eq(10L),
                anyList()))
                .thenReturn(false);

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));


        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        asset.getId(),
                        employee.getEmployeeId(),
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(mock(AssetAssignment.class)));

        Request request =
                requestService.raiseReplacementRequest(dto);

        assertEquals(
                RequestType.REPLACEMENT,
                request.getRequestType());
    }

    @Test
    void shouldRejectReplacementWhenAssetAvailable() {

        asset.setStatus(AssetStatus.AVAILABLE);

        ReplacementRequestDTO dto =
                ReplacementRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .priority(Priority.HIGH)
                        .reason("Replace")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseReplacementRequest(dto));
    }

    @Test
    void shouldRejectReplacementWhenDuplicateExists() {

        ReplacementRequestDTO dto =
                ReplacementRequestDTO.builder()
                        .employeeId(1L)
                        .assetId(10L)
                        .priority(Priority.HIGH)
                        .reason("Replace")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.existsByAsset_IdAndStatusIn(
                eq(10L),
                anyList()))
                .thenReturn(true);

        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        asset.getId(),
                        employee.getEmployeeId(),
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(mock(AssetAssignment.class)));

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseReplacementRequest(dto));
    }

// ==========================================================
// Repository Verification
// ==========================================================

    @Test
    void shouldPersistCorrectEmployee() {

        NewAssetRequestDTO dto =
                NewAssetRequestDTO.builder()
                        .employeeId(1L)
                        .requestedCategory(AssetCategory.LAPTOP)
                        .priority(Priority.HIGH)
                        .reason("Need Laptop")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        requestService.raiseNewAssetRequest(dto);

        ArgumentCaptor<Request> captor =
                ArgumentCaptor.forClass(Request.class);

        verify(requestRepository)
                .save(captor.capture());

        assertEquals(
                employee,
                captor.getValue().getEmployee());
    }

    @Test
    void shouldPersistCorrectRequestType() {

        NewAssetRequestDTO dto =
                NewAssetRequestDTO.builder()
                        .employeeId(1L)
                        .requestedCategory(AssetCategory.MONITOR)
                        .priority(Priority.MEDIUM)
                        .reason("Need")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        requestService.raiseNewAssetRequest(dto);

        ArgumentCaptor<Request> captor =
                ArgumentCaptor.forClass(Request.class);

        verify(requestRepository)
                .save(captor.capture());

        assertEquals(
                RequestType.NEW_ASSET,
                captor.getValue().getRequestType());
    }

    @Test
    void shouldThrowWhenRepairAssetDoesNotBelongToEmployee() {

        Employee anotherEmployee = Employee.builder()
                .employeeId(2L)
                .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        10L,
                        1L,
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.empty());

        RepairRequestDTO dto = new RepairRequestDTO();

        dto.setEmployeeId(1L);
        dto.setAssetId(10L);
        dto.setReason("Repair");

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseRepairRequest(dto));
    }

    @Test
    void shouldThrowWhenReturnAssetDoesNotBelongToEmployee() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        10L,
                        1L,
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.empty());

        ReturnRequestDTO dto = new ReturnRequestDTO();

        dto.setEmployeeId(1L);
        dto.setAssetId(10L);
        dto.setReason("Return");

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseReturnRequest(dto));
    }

    @Test
    void shouldThrowWhenReplacementAssetDoesNotBelongToEmployee() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(assignmentRepository
                .findByAsset_IdAndEmployeeEmployeeIdAndStatus(
                        10L,
                        1L,
                        AssignmentStatus.ACTIVE))
                .thenReturn(Optional.empty());

        ReplacementRequestDTO dto = new ReplacementRequestDTO();

        dto.setEmployeeId(1L);
        dto.setAssetId(10L);
        dto.setReason("Replace");

        assertThrows(
                InvalidRequestStateException.class,
                () -> requestService.raiseReplacementRequest(dto));
    }

}