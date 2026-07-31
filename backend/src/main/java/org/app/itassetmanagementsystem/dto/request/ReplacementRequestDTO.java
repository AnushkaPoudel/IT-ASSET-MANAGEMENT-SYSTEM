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
public class ReplacementRequestDTO {

    @NotNull(message = "Employee ID is required.")
    private Long employeeId;

    @NotNull(message = "Asset ID is required.")
    private Long assetId;

    @NotNull(message = "Priority is required.")
    private Priority priority;

    @NotBlank(message = "Reason is required.")
    @Size(max = 500, message = "Reason cannot exceed 500 characters.")
    private String reason;
}