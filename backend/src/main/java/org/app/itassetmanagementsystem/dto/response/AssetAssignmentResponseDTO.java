package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;
import org.app.itassetmanagementsystem.enums.RequestType;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetAssignmentResponseDTO {

    private Long assignmentId;

    // Employee
    private Long employeeId;
    private String employeeCode;
    private String employeeName;

    // Asset
    private Long assetId;
    private String assetCode;
    private String assetName;

    // Request
    private Long requestId;
    private RequestType requestType;

    // Assignment
    private LocalDate assignedDate;
    private LocalDate expectedReturnDate;
    private LocalDate returnedDate;

    private AssignmentStatus status;

    private String assignedBy;
    private String comments;

}