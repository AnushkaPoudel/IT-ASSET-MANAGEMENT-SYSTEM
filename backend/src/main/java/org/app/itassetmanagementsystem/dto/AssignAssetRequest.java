package org.app.itassetmanagementsystem.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AssignAssetRequest {

    private Long requestId;

    private Long employeeId;

    private Long assetId;

    private String assignedBy;

    private LocalDate expectedReturnDate;

    private String comments;

}