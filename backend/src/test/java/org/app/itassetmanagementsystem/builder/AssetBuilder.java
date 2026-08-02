package org.app.itassetmanagementsystem.builder;

import org.app.itassetmanagementsystem.enums.AssetCategory;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.util.constants.TestConstants;

import java.time.LocalDate;

public final class AssetBuilder {

    private AssetBuilder() {
    }

    public static Asset standardLaptop() {

        return Asset.builder()
                .assetCode(TestConstants.ASSET_CODE)
                .assetName(TestConstants.ASSET_NAME)
                .category(AssetCategory.LAPTOP)
                .brand(TestConstants.ASSET_BRAND)
                .model(TestConstants.ASSET_MODEL)
                .serialNumber(TestConstants.SERIAL_NUMBER)
                .purchaseDate(LocalDate.of(2025, 1, 10))
                .warrantyExpiry(LocalDate.of(2028, 1, 10))
                .status(AssetStatus.AVAILABLE)
                .location(TestConstants.LOCATION)
                .assetCondition(TestConstants.ASSET_CONDITION)
                .build();
    }
}