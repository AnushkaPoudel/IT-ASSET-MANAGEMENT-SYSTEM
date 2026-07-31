package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.DuplicateResourceException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssetServiceImpl implements AssetService {

    private final AssetRepository assetRepository;
    private final RequestRepository requestRepository;

    public AssetServiceImpl(AssetRepository assetRepository,
                            RequestRepository requestRepository) {

        this.assetRepository = assetRepository;
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional
    public Asset saveAsset(Asset asset) {

        validateDuplicateAsset(asset);

        // Every newly created asset starts as AVAILABLE.
        asset.setStatus(AssetStatus.AVAILABLE);

        return assetRepository.save(asset);
    }

    @Override
    public List<Asset> getAllAssets() {

        return assetRepository.findAll();
    }

    @Override
    public Asset getAssetById(Long id) {

        return getAssetByIdOrThrow(id);
    }

    @Override
    @Transactional
    public Asset updateAsset(Long id, Asset asset) {

        Asset existingAsset = getAssetByIdOrThrow(id);

        validateDuplicateAssetForUpdate(id, asset);

        existingAsset.setAssetCode(asset.getAssetCode());
        existingAsset.setAssetName(asset.getAssetName());
        existingAsset.setCategory(asset.getCategory());
        existingAsset.setBrand(asset.getBrand());
        existingAsset.setModel(asset.getModel());
        existingAsset.setSerialNumber(asset.getSerialNumber());
        existingAsset.setPurchaseDate(asset.getPurchaseDate());
        existingAsset.setWarrantyExpiry(asset.getWarrantyExpiry());
        existingAsset.setLocation(asset.getLocation());
        existingAsset.setAssetCondition(asset.getAssetCondition());

        // Status is intentionally NOT updated here.
        // Asset status changes only through dedicated business operations.

        return assetRepository.save(existingAsset);
    }

    @Override
    @Transactional
    public void deleteAsset(Long id) {

        Asset asset = getAssetByIdOrThrow(id);

        assetRepository.delete(asset);
    }

    @Override
    @Transactional
    public Asset startRepair(Long requestId) {

        Request request = getRequestByIdOrThrow(requestId);

        if (request.getRequestType() != RequestType.REPAIR) {
            throw new IllegalStateException("This is not a repair request.");
        }

        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only approved repair requests can be started.");
        }

        Asset asset = request.getAsset();

        asset.setStatus(AssetStatus.UNDER_REPAIR);

        request.setStatus(RequestStatus.IN_PROGRESS);

        assetRepository.save(asset);
        requestRepository.save(request);

        return asset;
    }

    @Override
    @Transactional
    public Asset completeRepair(Long requestId) {

        Request request = getRequestByIdOrThrow(requestId);

        if (request.getRequestType() != RequestType.REPAIR) {
            throw new IllegalStateException("This is not a repair request.");
        }

        if (request.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "Repair must be IN_PROGRESS before it can be completed.");
        }

        Asset asset = request.getAsset();

        asset.setStatus(AssetStatus.AVAILABLE);

        request.setStatus(RequestStatus.COMPLETED);
        request.setUpdatedAt(LocalDateTime.now());

        assetRepository.save(asset);
        requestRepository.save(request);

        return asset;
    }

    private Asset getAssetByIdOrThrow(Long id) {

        return assetRepository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));
    }

    private Request getRequestByIdOrThrow(Long id) {

        return requestRepository.findById(id)
                .orElseThrow(() -> new RequestNotFoundException(id));
    }

    private void validateDuplicateAsset(Asset asset) {

        if (assetRepository.existsByAssetCode(asset.getAssetCode())) {
            throw new DuplicateResourceException("Asset code already exists.");
        }

        if (assetRepository.existsBySerialNumber(asset.getSerialNumber())) {
            throw new DuplicateResourceException("Serial number already exists.");
        }
    }

    private void validateDuplicateAssetForUpdate(Long id, Asset asset) {

        assetRepository.findByAssetCode(asset.getAssetCode())
                .ifPresent(existingAsset -> {
                    if (!existingAsset.getId().equals(id)) {
                        throw new DuplicateResourceException("Asset code already exists.");
                    }
                });

        assetRepository.findBySerialNumber(asset.getSerialNumber())
                .ifPresent(existingAsset -> {
                    if (!existingAsset.getId().equals(id)) {
                        throw new DuplicateResourceException("Serial number already exists.");
                    }
                });
    }
}