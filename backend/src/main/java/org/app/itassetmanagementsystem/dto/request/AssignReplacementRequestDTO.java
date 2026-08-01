package org.app.itassetmanagementsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignReplacementRequestDTO {

    @NotNull(message = "Replacement Asset ID is required.")
    private Long replacementAssetId;

    @NotBlank(message = "Assigned By is required.")
    @Size(
            max = 100,
            message = "Assigned By cannot exceed 100 characters.")
    private String assignedBy;

    @NotBlank(message = "Comments are required.")
    @Size(
            max = 100,
            message = "Assigned By cannot exceed 100 characters.")
    private String comments;
}