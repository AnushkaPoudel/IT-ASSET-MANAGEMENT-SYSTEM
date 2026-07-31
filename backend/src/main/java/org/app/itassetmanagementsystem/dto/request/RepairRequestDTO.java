package org.app.itassetmanagementsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.app.itassetmanagementsystem.enums.Priority;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairRequestDTO {

    @NotNull(message = "Employee ID is required.")
    private Long employeeId;

    @NotNull(message = "Asset ID is required.")
    private Long assetId;

    @NotBlank(message = "Repair reason is required.")
    @Size(max = 500, message = "Repair reason cannot exceed 500 characters.")
    private String reason;

    @NotNull(message = "Priority is required.")
    private Priority priority;
}