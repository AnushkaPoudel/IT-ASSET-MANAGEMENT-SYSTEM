package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.AssetCategory;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class ActiveAssignmentDTO {

    private Long assignmentId;

    private String employeeCode;

    private String employeeName;

    private String assetCode;

    private String assetName;

    private AssetCategory category;

    private LocalDate assignedDate;

    private LocalDate expectedReturnDate;

    private String assignedBy;
}