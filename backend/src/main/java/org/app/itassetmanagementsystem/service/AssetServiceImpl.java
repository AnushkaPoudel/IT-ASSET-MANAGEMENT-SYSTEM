package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.exception.AssetNotFoundException;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetServiceImpl  implements AssetService {

    private final AssetRepository assetRepository;

    public AssetServiceImpl(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    @Override
    public Asset saveAsset(Asset asset){
        return assetRepository.save(asset);
    }

    @Override
    public List<Asset> getAllAssets(){
        return assetRepository.findAll();
    }

    @Override
    public Asset getAssetById(Long id){
        return assetRepository.findById(id)
                .orElseThrow(() -> new AssetNotFoundException(id));
    }

    @Override
    public Asset updateAsset(Long id,Asset asset){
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
    public void deleteAsset(Long id){
        assetRepository.deleteById(id);
    }
}
