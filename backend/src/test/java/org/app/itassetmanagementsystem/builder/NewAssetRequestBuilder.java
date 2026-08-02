package org.app.itassetmanagementsystem.builder;

import org.app.itassetmanagementsystem.dto.request.NewAssetRequestDTO;
import org.app.itassetmanagementsystem.enums.AssetCategory;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.util.constants.TestConstants;

public final class NewAssetRequestBuilder {

    private NewAssetRequestBuilder() {
    }

    public static NewAssetRequestDTO standard(Long employeeId) {

        return NewAssetRequestDTO.builder()
                .employeeId(employeeId)
                .requestedCategory(AssetCategory.LAPTOP)
                .priority(Priority.MEDIUM)
                .reason(TestConstants.NEW_ASSET_REASON)
                .build();
    }
}