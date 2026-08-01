package org.app.itassetmanagementsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.app.itassetmanagementsystem.enums.AssetCategory;
import org.app.itassetmanagementsystem.enums.Priority;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewAssetRequestDTO {

    @NotNull(message = "Employee ID is required.")
    private Long employeeId;

    @NotNull(message = "Asset category is required.")
    private AssetCategory requestedCategory;

    @NotNull(message = "Priority is required.")
    private Priority priority;

    @NotBlank(message = "Reason is required.")
    @Size(max = 500)
    private String reason;
}