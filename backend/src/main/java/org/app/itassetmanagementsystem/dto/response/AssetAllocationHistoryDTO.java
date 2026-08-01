package org.app.itassetmanagementsystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.AssignmentStatus;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
public class AssetAllocationHistoryDTO {

    private String employeeCode;

    private String employeeName;

    private String department;

    private LocalDate assignedDate;

    private LocalDate returnedDate;

    private AssignmentStatus assignmentStatus;
}