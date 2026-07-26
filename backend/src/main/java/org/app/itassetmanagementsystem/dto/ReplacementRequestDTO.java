package org.app.itassetmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.Priority;

@Getter
@Setter
public class ReplacementRequestDTO {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @NotNull(message = "Asset ID is required")
    private Long assetId;

    @NotNull(message = "Priority is required")
    private Priority priority;

    @NotBlank(message = "Reason is required")
    private String reason;
}