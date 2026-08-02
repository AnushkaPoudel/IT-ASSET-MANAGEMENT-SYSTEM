package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.enums.AssetCategory;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.DuplicateResourceException;
import org.app.itassetmanagementsystem.exception.InvalidRequestStateException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetRepository;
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
class AssetServiceTest {

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private RequestRepository requestRepository;

    @InjectMocks
    private AssetServiceImpl assetService;

    private Asset asset;
    private Request request;

    @BeforeEach
    void setUp() {

        asset = Asset.builder()
                .id(10L)
                .assetCode("AST001")
                .assetName("Dell Latitude")
                .category(AssetCategory.LAPTOP)
                .brand("Dell")
                .model("Latitude 5440")
                .serialNumber("SER123")
                .purchaseDate(LocalDate.of(2024,1,1))
                .warrantyExpiry(LocalDate.of(2027,1,1))
                .status(AssetStatus.AVAILABLE)
                .location("Bangalore")
                .assetCondition("Excellent")
                .build();

        request = Request.builder()
                .requestId(100L)
                .asset(asset)
                .requestType(RequestType.REPAIR)
                .status(RequestStatus.PENDING_ADMIN)
                .build();
    }

    // ==========================================================
    // Save Asset
    // ==========================================================

    @Test
    void shouldSaveAssetSuccessfully() {

        when(assetRepository.existsByAssetCode(asset.getAssetCode()))
                .thenReturn(false);

        when(assetRepository.existsBySerialNumber(asset.getSerialNumber()))
                .thenReturn(false);

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Asset saved =
                assetService.saveAsset(asset);

        assertEquals(
                AssetStatus.AVAILABLE,
                saved.getStatus());
    }

    @Test
    void shouldAlwaysSetStatusToAvailableWhenSaving() {

        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.existsByAssetCode(any()))
                .thenReturn(false);

        when(assetRepository.existsBySerialNumber(any()))
                .thenReturn(false);

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Asset saved =
                assetService.saveAsset(asset);

        assertEquals(
                AssetStatus.AVAILABLE,
                saved.getStatus());
    }

    @Test
    void shouldRejectDuplicateAssetCode() {

        when(assetRepository.existsByAssetCode(
                asset.getAssetCode()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> assetService.saveAsset(asset));
    }

    @Test
    void shouldRejectDuplicateSerialNumber() {

        when(assetRepository.existsByAssetCode(any()))
                .thenReturn(false);

        when(assetRepository.existsBySerialNumber(
                asset.getSerialNumber()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> assetService.saveAsset(asset));
    }

    @Test
    void shouldRejectInvalidWarrantyDates() {

        asset.setPurchaseDate(
                LocalDate.of(2025,1,1));

        asset.setWarrantyExpiry(
                LocalDate.of(2024,1,1));

        when(assetRepository.existsByAssetCode(any()))
                .thenReturn(false);

        when(assetRepository.existsBySerialNumber(any()))
                .thenReturn(false);

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.saveAsset(asset));
    }

    @Test
    void shouldAllowEqualPurchaseAndWarrantyDate() {

        LocalDate date =
                LocalDate.now();

        asset.setPurchaseDate(date);
        asset.setWarrantyExpiry(date);

        when(assetRepository.existsByAssetCode(any()))
                .thenReturn(false);

        when(assetRepository.existsBySerialNumber(any()))
                .thenReturn(false);

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Asset saved =
                assetService.saveAsset(asset);

        assertNotNull(saved);
    }

    @Test
    void shouldSaveWhenDatesAreNull() {

        asset.setPurchaseDate(null);
        asset.setWarrantyExpiry(null);

        when(assetRepository.existsByAssetCode(any()))
                .thenReturn(false);

        when(assetRepository.existsBySerialNumber(any()))
                .thenReturn(false);

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Asset saved =
                assetService.saveAsset(asset);

        assertNotNull(saved);
    }

    @Test
    void shouldPersistAvailableStatus() {

        when(assetRepository.existsByAssetCode(any()))
                .thenReturn(false);

        when(assetRepository.existsBySerialNumber(any()))
                .thenReturn(false);

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        assetService.saveAsset(asset);

        ArgumentCaptor<Asset> captor =
                ArgumentCaptor.forClass(Asset.class);

        verify(assetRepository)
                .save(captor.capture());

        assertEquals(
                AssetStatus.AVAILABLE,
                captor.getValue().getStatus());
    }

    // ==========================================================
    // Get Asset
    // ==========================================================

    @Test
    void shouldReturnAssetById() {

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        Asset result =
                assetService.getAssetById(10L);

        assertEquals(asset, result);
    }

    @Test
    void shouldThrowWhenAssetDoesNotExist() {

        when(assetRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                AssetNotFoundException.class,
                () -> assetService.getAssetById(10L));
    }

    @Test
    void shouldReturnAllAssets() {

        when(assetRepository.findAll())
                .thenReturn(List.of(asset));

        List<Asset> result =
                assetService.getAllAssets();

        assertEquals(1, result.size());
    }

    @Test
    void shouldReturnEmptyAssetList() {

        when(assetRepository.findAll())
                .thenReturn(List.of());

        assertTrue(
                assetService.getAllAssets().isEmpty());
    }

    // ==========================================================
    // Update Asset
    // ==========================================================

    @Test
    void shouldUpdateAssetSuccessfully() {

        Asset updated = Asset.builder()
                .assetCode("AST001")
                .assetName("HP EliteBook")
                .category(AssetCategory.LAPTOP)
                .brand("HP")
                .model("840 G10")
                .serialNumber("SER123")
                .purchaseDate(LocalDate.of(2024, 2, 1))
                .warrantyExpiry(LocalDate.of(2027, 2, 1))
                .location("Chennai")
                .assetCondition("Good")
                .status(AssetStatus.UNDER_REPAIR)
                .build();

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findByAssetCode(updated.getAssetCode()))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findBySerialNumber(updated.getSerialNumber()))
                .thenReturn(Optional.of(asset));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Asset result =
                assetService.updateAsset(
                        10L,
                        updated);

        assertEquals(
                "HP EliteBook",
                result.getAssetName());

        assertEquals(
                "HP",
                result.getBrand());

        // Status should NOT change through update()
        assertEquals(
                AssetStatus.AVAILABLE,
                result.getStatus());
    }

    @Test
    void shouldRejectUpdateWithDuplicateAssetCode() {

        Asset duplicate =
                Asset.builder()
                        .id(99L)
                        .assetCode("AST001")
                        .build();

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findByAssetCode("AST001"))
                .thenReturn(Optional.of(duplicate));

        assertThrows(
                DuplicateResourceException.class,
                () -> assetService.updateAsset(
                        10L,
                        asset));
    }

    @Test
    void shouldRejectUpdateWithDuplicateSerialNumber() {

        Asset duplicate =
                Asset.builder()
                        .id(99L)
                        .serialNumber("SER123")
                        .build();

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findByAssetCode(asset.getAssetCode()))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findBySerialNumber(asset.getSerialNumber()))
                .thenReturn(Optional.of(duplicate));

        assertThrows(
                DuplicateResourceException.class,
                () -> assetService.updateAsset(
                        10L,
                        asset));
    }

    @Test
    void shouldRejectUpdateWithInvalidWarrantyDates() {

        asset.setPurchaseDate(
                LocalDate.of(2025, 1, 1));

        asset.setWarrantyExpiry(
                LocalDate.of(2024, 1, 1));

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findByAssetCode(any()))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findBySerialNumber(any()))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.updateAsset(
                        10L,
                        asset));
    }

    @Test
    void shouldThrowWhenUpdatingUnknownAsset() {

        when(assetRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                AssetNotFoundException.class,
                () -> assetService.updateAsset(
                        10L,
                        asset));
    }

    // ==========================================================
    // Delete Asset
    // ==========================================================

    @Test
    void shouldDeleteAvailableAsset() {

        asset.setStatus(AssetStatus.AVAILABLE);

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assetService.deleteAsset(10L);

        verify(assetRepository)
                .delete(asset);
    }

    @Test
    void shouldRejectDeletingAssignedAsset() {

        asset.setStatus(AssetStatus.ASSIGNED);

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.deleteAsset(10L));
    }

    @Test
    void shouldRejectDeletingUnknownAsset() {

        when(assetRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                AssetNotFoundException.class,
                () -> assetService.deleteAsset(10L));
    }

    // ==========================================================
    // Repository Verification
    // ==========================================================

    @Test
    void shouldSaveUpdatedAssetExactlyOnce() {

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findByAssetCode(asset.getAssetCode()))
                .thenReturn(Optional.of(asset));

        when(assetRepository.findBySerialNumber(asset.getSerialNumber()))
                .thenReturn(Optional.of(asset));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        assetService.updateAsset(
                10L,
                asset);

        verify(assetRepository,
                times(1))
                .save(any(Asset.class));
    }

    @Test
    void shouldDeleteExactlyOnce() {

        when(assetRepository.findById(10L))
                .thenReturn(Optional.of(asset));

        assetService.deleteAsset(10L);

        verify(assetRepository,
                times(1))
                .delete(asset);
    }
    // ==========================================================
    // Start Repair
    // ==========================================================

    @Test
    void shouldStartRepairSuccessfully() {

        request.setStatus(RequestStatus.PENDING_ADMIN);
        request.setRequestType(RequestType.REPAIR);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Asset result =
                assetService.startRepair(100L);

        assertEquals(
                AssetStatus.UNDER_REPAIR,
                result.getStatus());

        assertEquals(
                RequestStatus.IN_PROGRESS,
                request.getStatus());
    }

    @Test
    void shouldThrowWhenRepairRequestNotFound() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                RequestNotFoundException.class,
                () -> assetService.startRepair(100L));
    }

    @Test
    void shouldRejectStartingNonRepairRequest() {

        request.setRequestType(RequestType.RETURN);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.startRepair(100L));
    }

    @Test
    void shouldRejectStartingRepairWhenNotPendingAdmin() {

        request.setStatus(RequestStatus.PENDING_MANAGER);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.startRepair(100L));
    }

    @Test
    void shouldRejectStartingRepairWithoutAsset() {

        request.setAsset(null);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.startRepair(100L));
    }

    // ==========================================================
    // Complete Repair
    // ==========================================================

    @Test
    void shouldCompleteRepairSuccessfully() {

        asset.setStatus(AssetStatus.UNDER_REPAIR);

        request.setStatus(RequestStatus.IN_PROGRESS);
        request.setRequestType(RequestType.REPAIR);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Asset result =
                assetService.completeRepair(100L);

        assertEquals(
                AssetStatus.ASSIGNED,
                result.getStatus());

        assertEquals(
                RequestStatus.COMPLETED,
                request.getStatus());
    }

    @Test
    void shouldRejectCompletingRepairWhenRequestNotFound() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                RequestNotFoundException.class,
                () -> assetService.completeRepair(100L));
    }

    @Test
    void shouldRejectCompletingNonRepairRequest() {

        request.setStatus(RequestStatus.IN_PROGRESS);
        request.setRequestType(RequestType.RETURN);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.completeRepair(100L));
    }

    @Test
    void shouldRejectCompletingRepairWhenNotInProgress() {

        request.setStatus(RequestStatus.PENDING_ADMIN);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.completeRepair(100L));
    }

    @Test
    void shouldRejectCompletingRepairWithoutAsset() {

        request.setStatus(RequestStatus.IN_PROGRESS);
        request.setAsset(null);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        assertThrows(
                InvalidRequestStateException.class,
                () -> assetService.completeRepair(100L));
    }

    // ==========================================================
    // Repository Verification
    // ==========================================================

    @Test
    void shouldSaveAssetAndRequestWhenStartingRepair() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        assetService.startRepair(100L);

        verify(assetRepository, times(1))
                .save(any(Asset.class));

        verify(requestRepository, times(1))
                .save(any(Request.class));
    }

    @Test
    void shouldSaveAssetAndRequestWhenCompletingRepair() {

        request.setStatus(RequestStatus.IN_PROGRESS);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        assetService.completeRepair(100L);

        verify(assetRepository, times(1))
                .save(any(Asset.class));

        verify(requestRepository, times(1))
                .save(any(Request.class));
    }

    @Test
    void shouldUpdateRequestTimestampWhenStartingRepair() {

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        assetService.startRepair(100L);

        assertNotNull(request.getUpdatedAt());
    }

    @Test
    void shouldUpdateRequestTimestampWhenCompletingRepair() {

        request.setStatus(RequestStatus.IN_PROGRESS);

        when(requestRepository.findById(100L))
                .thenReturn(Optional.of(request));

        when(assetRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        when(requestRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        assetService.completeRepair(100L);

        assertNotNull(request.getUpdatedAt());
    }

}