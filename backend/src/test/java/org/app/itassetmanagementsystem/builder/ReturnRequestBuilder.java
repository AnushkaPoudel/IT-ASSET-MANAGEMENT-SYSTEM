package org.app.itassetmanagementsystem.builder;

import org.app.itassetmanagementsystem.dto.request.ReturnRequestDTO;
import org.app.itassetmanagementsystem.util.constants.TestConstants;

public final class ReturnRequestBuilder {

    private ReturnRequestBuilder() {
    }

    public static ReturnRequestDTO standard(
            Long employeeId,
            Long assetId) {

        return ReturnRequestDTO.builder()
                .employeeId(employeeId)
                .assetId(assetId)
                .reason(TestConstants.RETURN_REASON)
                .build();
    }
}