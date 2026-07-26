package org.app.itassetmanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.Priority;

@Getter
@Setter
public class RepairRequestDTO {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @NotNull(message = "Asset ID is required")
    private Long assetId;

    @NotBlank(message = "Repair reason is required")
    private String reason;

    @NotNull(message = "Priority is required")
    private Priority priority;

}