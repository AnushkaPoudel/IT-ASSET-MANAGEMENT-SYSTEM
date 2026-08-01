package org.app.itassetmanagementsystem.mapper;

import org.app.itassetmanagementsystem.dto.request.AssetRequestDTO;
import org.app.itassetmanagementsystem.dto.response.AssetResponseDTO;
import org.app.itassetmanagementsystem.model.Asset;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AssetMapper {

    public Asset toEntity(AssetRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        return Asset.builder()
                .assetCode(dto.getAssetCode())
                .assetName(dto.getAssetName())
                .category(dto.getCategory())
                .brand(dto.getBrand())
                .model(dto.getModel())
                .serialNumber(dto.getSerialNumber())
                .purchaseDate(dto.getPurchaseDate())
                .warrantyExpiry(dto.getWarrantyExpiry())
                .location(dto.getLocation())
                .assetCondition(dto.getAssetCondition())
                .build();
    }

    public AssetResponseDTO toResponseDTO(Asset asset) {

        if (asset == null) {
            return null;
        }

        return AssetResponseDTO.builder()
                .id(asset.getId())
                .assetCode(asset.getAssetCode())
                .assetName(asset.getAssetName())
                .category(asset.getCategory())
                .brand(asset.getBrand())
                .model(asset.getModel())
                .serialNumber(asset.getSerialNumber())
                .purchaseDate(asset.getPurchaseDate())
                .warrantyExpiry(asset.getWarrantyExpiry())
                .status(asset.getStatus())
                .location(asset.getLocation())
                .assetCondition(asset.getAssetCondition())
                .build();
    }

    public List<AssetResponseDTO> toResponseDTOList(List<Asset> assets) {
        if (assets == null) {
            return List.of();
        }
        return assets.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public void updateEntity(AssetRequestDTO dto, Asset asset) {

        if (dto == null || asset == null) {
            return;
        }

        asset.setAssetCode(dto.getAssetCode());
        asset.setAssetName(dto.getAssetName());
        asset.setCategory(dto.getCategory());
        asset.setBrand(dto.getBrand());
        asset.setModel(dto.getModel());
        asset.setSerialNumber(dto.getSerialNumber());
        asset.setPurchaseDate(dto.getPurchaseDate());
        asset.setWarrantyExpiry(dto.getWarrantyExpiry());
        asset.setLocation(dto.getLocation());
        asset.setAssetCondition(dto.getAssetCondition());
    }
}