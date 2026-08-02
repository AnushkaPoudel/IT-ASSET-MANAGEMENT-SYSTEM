package org.app.itassetmanagementsystem.builder;

import org.app.itassetmanagementsystem.dto.request.AssetRequestDTO;
import org.app.itassetmanagementsystem.enums.AssetCategory;

import java.time.LocalDate;

public final class AssetRequestBuilder {

    private AssetRequestBuilder() {
    }

    public static AssetRequestDTO standardLaptop() {

        return AssetRequestDTO.builder()
                .assetCode("AST001")
                .assetName("Dell Latitude 5440")
                .category(AssetCategory.LAPTOP)
                .brand("Dell")
                .model("Latitude 5440")
                .serialNumber("SN-10001")
                .purchaseDate(LocalDate.of(2025, 1, 10))
                .warrantyExpiry(LocalDate.of(2028, 1, 10))
                .location("Bangalore Office")
                .assetCondition("NEW")
                .build();
    }
}