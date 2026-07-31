package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class EmployeeAssetHistoryDTO {

    private String assetCode;

    private String assetName;

    private String category;

    private LocalDate assignedDate;

    private LocalDate returnedDate;

    private String assignmentStatus;
}