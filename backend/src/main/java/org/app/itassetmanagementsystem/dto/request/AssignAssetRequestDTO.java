package org.app.itassetmanagementsystem.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignAssetRequestDTO {

    @NotNull(message = "Request ID is required.")
    private Long requestId;

    @NotNull(message = "Employee ID is required.")
    private Long employeeId;

    @NotNull(message = "Asset ID is required.")
    private Long assetId;

    @NotBlank(message = "Assigned By is required.")
    @Size(max = 100, message = "Assigned By cannot exceed 100 characters.")
    private String assignedBy;

    @NotNull(message = "Expected return date is required.")
    @Future(message = "Expected return date must be in the future.")
    private LocalDate expectedReturnDate;

    @NotBlank(message = "Comments are required.")
    @Size(max = 500, message = "Comments cannot exceed 500 characters.")
    private String comments;
}