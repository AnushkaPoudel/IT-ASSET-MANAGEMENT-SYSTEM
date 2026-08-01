package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.AssetCategory;
import org.app.itassetmanagementsystem.enums.AssetStatus;

@Getter
@Setter
@AllArgsConstructor
public class DamagedAssetDTO {

    private String assetCode;

    private String assetName;

    private AssetCategory category;

    private String brand;

    private String model;

    private String location;

    private String assetCondition;

    private AssetStatus status;
}