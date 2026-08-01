package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.app.itassetmanagementsystem.enums.Priority;
import org.app.itassetmanagementsystem.enums.RequestStatus;
import org.app.itassetmanagementsystem.enums.RequestType;
import org.app.itassetmanagementsystem.enums.AssetCategory;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestResponseDTO {

    private Long requestId;

    // Employee Information
    private Long employeeId;
    private String employeeCode;
    private String employeeName;

    // Asset Information
    private Long assetId;
    private String assetCode;
    private String assetName;
    private AssetCategory requestedCategory;

    // Request Information
    private RequestType requestType;
    private RequestStatus status;
    private Priority priority;

    private String reason;
    private String managerComments;

    // Audit Information
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}