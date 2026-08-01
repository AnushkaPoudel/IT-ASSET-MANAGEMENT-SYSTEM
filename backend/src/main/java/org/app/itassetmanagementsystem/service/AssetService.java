package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.model.Asset;

import java.util.List;

public interface AssetService {

    Asset saveAsset(Asset asset);

    List<Asset> getAllAssets();

    Asset getAssetById(Long id);

    Asset updateAsset(Long id, Asset asset);

    void deleteAsset(Long id);

    Asset startRepair(Long requestId);

    Asset completeRepair(Long requestId);
}
