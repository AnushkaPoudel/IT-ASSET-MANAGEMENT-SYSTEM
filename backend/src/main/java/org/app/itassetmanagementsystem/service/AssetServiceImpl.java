package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.exception.RequestNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssetServiceImpl  implements AssetService {

    private final AssetRepository assetRepository;
    private RequestRepository requestRepository = null;

    public AssetServiceImpl(AssetRepository assetRepository,
                            RequestRepository requestRepository) {

        this.assetRepository = assetRepository;
        this.requestRepository = requestRepository;
    }

    @Override
    public Asset saveAsset(Asset asset) {
        return assetRepository.save(asset);
    }

    @Override
    public List<Asset> getAllAssets() {
        return assetRepository.findAll();
    }

    @Override
    public Asset getAssetById(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));
    }

    @Override
    public Asset updateAsset(Long id, Asset asset) {
        Asset existingAsset = assetRepository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));

        existingAsset.setAssetName(asset.getAssetName());
        existingAsset.setAssetCode(asset.getAssetCode());
        existingAsset.setCategory(asset.getCategory());
        existingAsset.setBrand(asset.getBrand());
        existingAsset.setModel(asset.getModel());
        existingAsset.setSerialNumber(asset.getSerialNumber());
        existingAsset.setPurchaseDate(asset.getPurchaseDate());
        existingAsset.setWarrantyExpiry(asset.getWarrantyExpiry());
        existingAsset.setStatus(asset.getStatus());
        existingAsset.setLocation(asset.getLocation());
        existingAsset.setAssetCondition(asset.getAssetCondition());

        return assetRepository.save(existingAsset);

    }

    @Override
    public void deleteAsset(Long id) {
        assetRepository.deleteById(id);
    }

    @Override
    public Asset startRepair(Long requestId) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException(requestId));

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
    public Asset completeRepair(Long requestId) {

        Request request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RequestNotFoundException(requestId));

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
}