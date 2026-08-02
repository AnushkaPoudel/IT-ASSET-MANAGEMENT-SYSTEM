package org.app.itassetmanagementsystem.builder;

import org.app.itassetmanagementsystem.dto.request.ReplacementRequestDTO;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.util.constants.TestConstants;

public final class ReplacementRequestBuilder {

    private ReplacementRequestBuilder() {
    }

    public static ReplacementRequestDTO standard(
            Long employeeId,
            Long assetId) {

        return ReplacementRequestDTO.builder()
                .employeeId(employeeId)
                .assetId(assetId)
                .priority(Priority.HIGH)
                .reason(TestConstants.REPLACEMENT_REASON)
                .build();
    }
}