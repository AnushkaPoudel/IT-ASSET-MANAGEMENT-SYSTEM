package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.dto.request.AssignAssetRequestDTO;
import org.app.itassetmanagementsystem.dto.request.AssignReplacementRequestDTO;
import org.app.itassetmanagementsystem.enums.AssetCategory;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.enums.EmployeeStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.AssetUnavailableException;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetAssignmentServiceTest {

    @Mock
    private AssetAssignmentRepository assignmentRepository;

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private AssetAssignmentServiceImpl service;

    private Employee employee;
    private Asset asset;
    private Request request;
    private AssignAssetRequestDTO dto;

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
                .status(AssetStatus.AVAILABLE)
                .build();

        request = Request.builder()
                .requestId(100L)
                .employee(employee)
                .requestedCategory(AssetCategory.LAPTOP)
                .requestType(RequestType.NEW_ASSET)
                .status(RequestStatus.PENDING_ADMIN)
                .build();

        dto = AssignAssetRequestDTO.builder()
                .requestId(100L)
                .employeeId(1L)
                .assetId(10L)
                .assignedBy("Admin")
                .comments("Initial Assignment")
                .expectedReturnDate(LocalDate.now().plusYears(2))
                .build();
    }

    // ==========================================================
    // Assign Asset
    // ==========================================================

    @Test
    void shouldAssignAssetSuccessfully() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        AssetAssignment assignment =
                service.assignAsset(dto);

        assertNotNull(assignment);

        assertEquals(employee,
                assignment.getEmployee());

        assertEquals(asset,
                assignment.getAsset());

        assertEquals(
                AssignmentStatus.ACTIVE,
                assignment.getStatus());

        assertEquals(
                AssetStatus.ASSIGNED,
                asset.getStatus());

        assertEquals(
                RequestStatus.COMPLETED,
                request.getStatus());
    }

    @Test
    void shouldThrowWhenRequestNotFound() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                RequestNotFoundException.class,
                () -> service.assignAsset(dto));
    }

    @Test
    void shouldThrowWhenEmployeeNotFound() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> service.assignAsset(dto));
    }

    @Test
    void shouldThrowWhenAssetNotFound() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                AssetNotFoundException.class,
                () -> service.assignAsset(dto));
    }

    @Test
    void shouldRejectRequestNotPendingAdmin() {

        request.setStatus(RequestStatus.PENDING_MANAGER);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.assignAsset(dto));
    }

    @Test
    void shouldRejectDifferentEmployee() {

        Employee another =
                Employee.builder()
                        .employeeId(99L)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(another));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.assignAsset(dto));
    }

    @Test
    void shouldRejectDifferentCategory() {

        asset.setCategory(AssetCategory.MONITOR);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.assignAsset(dto));
    }

    @Test
    void shouldRejectUnavailableAsset() {

        asset.setStatus(AssetStatus.ASSIGNED);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assertThrows(
                AssetUnavailableException.class,
                () -> service.assignAsset(dto));
    }

    @Test
    void shouldPersistAssignmentStatusAsActive() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.assignAsset(dto);

        ArgumentCaptor<AssetAssignment> captor =
                ArgumentCaptor.forClass(
                        AssetAssignment.class);

        verify(assignmentRepository)
                .save(captor.capture());

        assertEquals(
                AssignmentStatus.ACTIVE,
                captor.getValue().getStatus());
    }

    @Test
    void shouldPersistAssignedBy() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.assignAsset(dto);

        ArgumentCaptor<AssetAssignment> captor =
                ArgumentCaptor.forClass(
                        AssetAssignment.class);

        verify(assignmentRepository)
                .save(captor.capture());

        assertEquals(
                "Admin",
                captor.getValue().getAssignedBy());
    }

    @Test
    void shouldPersistExpectedReturnDate() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.assignAsset(dto);

        ArgumentCaptor<AssetAssignment> captor =
                ArgumentCaptor.forClass(
                        AssetAssignment.class);

        verify(assignmentRepository)
                .save(captor.capture());

        assertEquals(
                dto.getExpectedReturnDate(),
                captor.getValue().getExpectedReturnDate());
    }

    @Test
    void shouldVerifyRepositoriesCalled() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.assignAsset(dto);

        verify(requestRepository).save(any());

        verify(assetRepository).save(any());

        verify(assignmentRepository).save(any());
    }

    // ==========================================================
// Return Asset
// ==========================================================

    @Test
    void shouldReturnAssetSuccessfully() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment = AssetAssignment.builder()
                .assignmentId(1L)
                .asset(asset)
                .request(request)
                .status(AssignmentStatus.ACTIVE)
                .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        AssetAssignment returned =
                service.returnAsset(100L);

        assertEquals(
                AssignmentStatus.RETURNED,
                returned.getStatus());

        assertEquals(
                AssetStatus.AVAILABLE,
                asset.getStatus());

        assertEquals(
                RequestStatus.COMPLETED,
                request.getStatus());

        assertNotNull(
                returned.getReturnedDate());
    }

    @Test
    void shouldThrowWhenReturnRequestHasNoAsset() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(null);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.returnAsset(100L));
    }

    @Test
    void shouldThrowWhenNoActiveAssignmentExists() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(
                org.app.itassetmanagementsystem.exception.ActiveAssignmentNotFoundException.class,
                () -> service.returnAsset(100L));
    }

    @Test
    void shouldRejectAlreadyReturnedAssignment() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.RETURNED)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.returnAsset(100L));
    }

    @Test
    void shouldRejectWrongRequestType() {

        request.setRequestType(RequestType.REPAIR);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.returnAsset(100L));
    }

    @Test
    void shouldRejectReturnWhenRequestNotApproved() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.returnAsset(100L));
    }

    @Test
    void shouldRejectAssignmentWithoutAsset() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(null)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.returnAsset(100L));
    }

    @Test
    void shouldSetReturnedDate() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.returnAsset(100L);

        assertNotNull(
                assignment.getReturnedDate());
    }

    @Test
    void shouldSetAssignmentStatusReturned() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.returnAsset(100L);

        assertEquals(
                AssignmentStatus.RETURNED,
                assignment.getStatus());
    }

    @Test
    void shouldMarkAssetAvailableAfterReturn() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.returnAsset(100L);

        assertEquals(
                AssetStatus.AVAILABLE,
                asset.getStatus());
    }

    @Test
    void shouldMarkRequestCompletedAfterReturn() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.returnAsset(100L);

        assertEquals(
                RequestStatus.COMPLETED,
                request.getStatus());
    }

    @Test
    void shouldVerifyRepositoriesDuringReturn() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.returnAsset(100L);

        verify(requestRepository).save(any());
        verify(assetRepository).save(any());
        verify(assignmentRepository).save(any());
    }
    // ==========================================================
// Replace Asset
// ==========================================================

    @Test
    void shouldReplaceAssetSuccessfully() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(asset);

        Asset replacementAsset = Asset.builder()
                .id(20L)
                .category(AssetCategory.LAPTOP)
                .status(AssetStatus.AVAILABLE)
                .build();

        AssetAssignment oldAssignment = AssetAssignment.builder()
                .asset(asset)
                .employee(employee)
                .status(AssignmentStatus.ACTIVE)
                .expectedReturnDate(LocalDate.now().plusYears(1))
                .build();

        var dto = new AssignReplacementRequestDTO();
        dto.setReplacementAssetId(20L);
        dto.setAssignedBy("Admin");
        dto.setComments("Replacement");

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.findById(20L))
                .thenReturn(Optional.of(replacementAsset));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(oldAssignment));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        AssetAssignment assignment =
                service.replaceAsset(100L, dto);

        assertEquals(
                replacementAsset,
                assignment.getAsset());

        assertEquals(
                AssetStatus.DAMAGED,
                asset.getStatus());

        assertEquals(
                AssetStatus.ASSIGNED,
                replacementAsset.getStatus());

        assertEquals(
                RequestStatus.COMPLETED,
                request.getStatus());
    }

    @Test
    void shouldThrowWhenReplacementRequestNotFound() {

        var dto = new AssignReplacementRequestDTO();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                RequestNotFoundException.class,
                () -> service.replaceAsset(100L, dto));
    }

    @Test
    void shouldRejectWhenRequestTypeIsNotReplacement() {

        request.setRequestType(RequestType.REPAIR);

        var dto = new AssignReplacementRequestDTO();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.replaceAsset(100L, dto));
    }

    @Test
    void shouldRejectWhenRequestNotPendingAdmin() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_MANAGER);

        var dto = new AssignReplacementRequestDTO();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.replaceAsset(100L, dto));
    }

    @Test
    void shouldRejectWhenOldAssetMissing() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(null);

        var dto = new AssignReplacementRequestDTO();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.replaceAsset(100L, dto));
    }

    @Test
    void shouldRejectWhenReplacementAssetNotFound() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(asset);

        var dto = new AssignReplacementRequestDTO();
        dto.setReplacementAssetId(20L);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.findById(20L))
                .thenReturn(Optional.empty());

        assertThrows(
                AssetNotFoundException.class,
                () -> service.replaceAsset(100L, dto));
    }

    @Test
    void shouldRejectWhenReplacementAssetSameAsOldAsset() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(asset);

        var dto = new AssignReplacementRequestDTO();
        dto.setReplacementAssetId(asset.getId());

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.findById(asset.getId()))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> service.replaceAsset(100L, dto));
    }

    @Test
    void shouldRejectUnavailableReplacementAsset() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(asset);

        Asset replacement = Asset.builder()
                .id(20L)
                .status(AssetStatus.ASSIGNED)
                .build();

        var dto = new AssignReplacementRequestDTO();
        dto.setReplacementAssetId(20L);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.findById(20L))
                .thenReturn(Optional.of(replacement));

        assertThrows(
                AssetUnavailableException.class,
                () -> service.replaceAsset(100L, dto));
    }

    @Test
    void shouldCloseOldAssignment() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(asset);

        Asset replacement = Asset.builder()
                .id(20L)
                .category(AssetCategory.LAPTOP)
                .status(AssetStatus.AVAILABLE)
                .build();

        AssetAssignment oldAssignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .employee(employee)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        var dto = new AssignReplacementRequestDTO();
        dto.setReplacementAssetId(20L);
        dto.setAssignedBy("Admin");
        dto.setComments("Replacement");

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.findById(20L))
                .thenReturn(Optional.of(replacement));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(oldAssignment));

        when(requestRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(assetRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(assignmentRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.replaceAsset(100L, dto);

        assertEquals(
                AssignmentStatus.RETURNED,
                oldAssignment.getStatus());

        assertNotNull(
                oldAssignment.getReturnedDate());
    }

    @Test
    void shouldCarryForwardExpectedReturnDate() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(asset);

        LocalDate expected =
                LocalDate.now().plusMonths(8);

        Asset replacement = Asset.builder()
                .id(20L)
                .category(AssetCategory.LAPTOP)
                .status(AssetStatus.AVAILABLE)
                .build();

        AssetAssignment oldAssignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .employee(employee)
                        .status(AssignmentStatus.ACTIVE)
                        .expectedReturnDate(expected)
                        .build();

        var dto = new AssignReplacementRequestDTO();
        dto.setReplacementAssetId(20L);
        dto.setAssignedBy("Admin");
        dto.setComments("Replacement");

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.findById(20L))
                .thenReturn(Optional.of(replacement));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(oldAssignment));

        when(requestRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(assetRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(assignmentRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        AssetAssignment assignment =
                service.replaceAsset(100L, dto);

        assertEquals(
                expected,
                assignment.getExpectedReturnDate());
    }

    @Test
    void shouldVerifyRepositoriesCalledDuringReplacement() {

        request.setRequestType(RequestType.REPLACEMENT);
        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setAsset(asset);

        Asset replacement = Asset.builder()
                .id(20L)
                .category(AssetCategory.LAPTOP)
                .status(AssetStatus.AVAILABLE)
                .build();

        AssetAssignment oldAssignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .employee(employee)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        var dto = new AssignReplacementRequestDTO();
        dto.setReplacementAssetId(20L);
        dto.setAssignedBy("Admin");
        dto.setComments("Replacement");

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.findById(20L))
                .thenReturn(Optional.of(replacement));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(oldAssignment));

        when(requestRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(assetRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(assignmentRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.replaceAsset(100L, dto);

        verify(assetRepository, atLeastOnce()).save(any());
        verify(assignmentRepository, atLeastOnce()).save(any());
        verify(requestRepository).save(any());
    }
    // ==========================================================
// Retrieval Methods
// ==========================================================

    @Test
    void shouldReturnAssignmentsByEmployee() {

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .assignmentId(1L)
                        .employee(employee)
                        .asset(asset)
                        .build();

        when(assignmentRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of(assignment));

        List<AssetAssignment> result =
                service.getAssignmentsByEmployee(1L);

        assertEquals(1, result.size());

        assertEquals(
                assignment,
                result.get(0));
    }

    @Test
    void shouldReturnEmptyAssignmentsWhenEmployeeHasNone() {

        when(assignmentRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of());

        List<AssetAssignment> result =
                service.getAssignmentsByEmployee(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnActiveAssignments() {

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(assignmentRepository.findByStatus(
                AssignmentStatus.ACTIVE))
                .thenReturn(List.of(assignment));

        List<AssetAssignment> result =
                service.getActiveAssignments();

        assertEquals(1, result.size());

        assertEquals(
                AssignmentStatus.ACTIVE,
                result.get(0).getStatus());
    }

    @Test
    void shouldReturnNoActiveAssignments() {

        when(assignmentRepository.findByStatus(
                AssignmentStatus.ACTIVE))
                .thenReturn(List.of());

        List<AssetAssignment> result =
                service.getActiveAssignments();

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAssetHistory() {

        AssetAssignment assignment1 =
                AssetAssignment.builder()
                        .assignmentId(1L)
                        .build();

        AssetAssignment assignment2 =
                AssetAssignment.builder()
                        .assignmentId(2L)
                        .build();

        when(assignmentRepository.findByAsset_Id(10L))
                .thenReturn(
                        List.of(
                                assignment1,
                                assignment2));

        List<AssetAssignment> result =
                service.getAssetHistory(10L);

        assertEquals(2, result.size());
    }

    @Test
    void shouldReturnEmptyAssetHistory() {

        when(assignmentRepository.findByAsset_Id(10L))
                .thenReturn(List.of());

        List<AssetAssignment> result =
                service.getAssetHistory(10L);

        assertTrue(result.isEmpty());
    }

// ==========================================================
// Repository Verification
// ==========================================================

    @Test
    void shouldCallRepositoryForEmployeeAssignments() {

        when(assignmentRepository.findByEmployeeEmployeeId(1L))
                .thenReturn(List.of());

        service.getAssignmentsByEmployee(1L);

        verify(assignmentRepository)
                .findByEmployeeEmployeeId(1L);
    }

    @Test
    void shouldCallRepositoryForActiveAssignments() {

        when(assignmentRepository.findByStatus(
                AssignmentStatus.ACTIVE))
                .thenReturn(List.of());

        service.getActiveAssignments();

        verify(assignmentRepository)
                .findByStatus(
                        AssignmentStatus.ACTIVE);
    }

    @Test
    void shouldCallRepositoryForAssetHistory() {

        when(assignmentRepository.findByAsset_Id(10L))
                .thenReturn(List.of());

        service.getAssetHistory(10L);

        verify(assignmentRepository)
                .findByAsset_Id(10L);
    }

// ==========================================================
// State Verification
// ==========================================================

    @Test
    void shouldSaveReturnedAssignmentOnce() {

        request.setRequestType(RequestType.RETURN);
        request.setStatus(RequestStatus.APPROVED);
        request.setAsset(asset);

        AssetAssignment assignment =
                AssetAssignment.builder()
                        .asset(asset)
                        .status(AssignmentStatus.ACTIVE)
                        .build();

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assignmentRepository.findByAsset_IdAndStatus(
                asset.getId(),
                AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(assignment));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.returnAsset(100L);

        verify(assignmentRepository,
                times(1))
                .save(any());
    }

    @Test
    void shouldSaveCompletedRequestOnce() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.assignAsset(dto);

        verify(requestRepository,
                times(1))
                .save(any(Request.class));
    }

    @Test
    void shouldSaveAssignedAssetOnce() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(assignmentRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        service.assignAsset(dto);

        verify(assetRepository,
                times(1))
                .save(any(Asset.class));
    }
}