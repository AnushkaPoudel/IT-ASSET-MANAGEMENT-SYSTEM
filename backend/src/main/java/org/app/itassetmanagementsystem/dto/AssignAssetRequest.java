package org.app.itassetmanagementsystem.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AssignAssetRequest {

    @NotNull(message = "Request ID is required")
    private Long requestId;

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @NotNull(message = "Asset ID is required")
    private Long assetId;

    @NotBlank(message = "Assigned By cannot be empty")
    private String assignedBy;

    @NotNull(message = "Expected return date is required")
    @Future(message = "Expected return date must be in the future")
    private LocalDate expectedReturnDate;

    @NotBlank(message = "Comments cannot be empty")
    private String comments;

}