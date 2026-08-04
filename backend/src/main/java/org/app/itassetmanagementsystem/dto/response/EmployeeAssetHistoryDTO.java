package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.AssetCategory;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class EmployeeAssetHistoryDTO {

    private Long assetId;

    private String assetCode;

    private String assetName;

    private AssetCategory category;

    private LocalDate assignedDate;

    private LocalDate returnedDate;

    private String assignmentStatus;
}