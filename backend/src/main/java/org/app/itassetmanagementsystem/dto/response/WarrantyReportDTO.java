package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class WarrantyReportDTO {

    private String assetCode;

    private String assetName;

    private String category;

    private String brand;

    private String model;

    private LocalDate purchaseDate;

    private LocalDate warrantyExpiry;

    private String status;
}