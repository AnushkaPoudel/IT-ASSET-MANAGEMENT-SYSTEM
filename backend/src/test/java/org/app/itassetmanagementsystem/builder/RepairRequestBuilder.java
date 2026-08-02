package org.app.itassetmanagementsystem.builder;

import org.app.itassetmanagementsystem.dto.request.RepairRequestDTO;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.util.constants.TestConstants;

public final class RepairRequestBuilder {

    private RepairRequestBuilder() {
    }

    public static RepairRequestDTO standard(
            Long employeeId,
            Long assetId) {

        return RepairRequestDTO.builder()
                .employeeId(employeeId)
                .assetId(assetId)
                .priority(Priority.HIGH)
                .reason(TestConstants.REPAIR_REASON)
                .build();
    }
}