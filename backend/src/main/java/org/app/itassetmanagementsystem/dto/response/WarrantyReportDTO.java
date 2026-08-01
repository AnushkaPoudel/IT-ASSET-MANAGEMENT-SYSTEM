package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.AssetCategory;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class WarrantyReportDTO {

    private String assetCode;

    private String assetName;

    private AssetCategory category;

    private String brand;

    private String model;

    private LocalDate purchaseDate;

    private LocalDate warrantyExpiry;

    private String status;
}