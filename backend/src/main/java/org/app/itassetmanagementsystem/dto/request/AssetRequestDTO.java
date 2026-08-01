package org.app.itassetmanagementsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.app.itassetmanagementsystem.enums.AssetCategory;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssetRequestDTO {

    @NotBlank(message = "Asset code is required.")
    @Size(max = 50, message = "Asset code cannot exceed 50 characters.")
    private String assetCode;

    @NotBlank(message = "Asset name is required.")
    @Size(max = 100, message = "Asset name cannot exceed 100 characters.")
    private String assetName;

    @NotNull(message = "Category is required.")
    private AssetCategory category;

    @Size(max = 50, message = "Brand cannot exceed 50 characters.")
    private String brand;

    @Size(max = 50, message = "Model cannot exceed 50 characters.")
    private String model;

    @NotBlank(message = "Serial number is required.")
    @Size(max = 100, message = "Serial number cannot exceed 100 characters.")
    private String serialNumber;

    private LocalDate purchaseDate;

    private LocalDate warrantyExpiry;

    @Size(max = 100, message = "Location cannot exceed 100 characters.")
    private String location;

    @Size(max = 50, message = "Asset condition cannot exceed 50 characters.")
    private String assetCondition;
}