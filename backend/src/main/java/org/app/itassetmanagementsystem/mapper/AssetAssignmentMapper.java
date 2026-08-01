package org.app.itassetmanagementsystem.mapper;

import org.app.itassetmanagementsystem.dto.response.AssetAssignmentResponseDTO;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class AssetAssignmentMapper {

    public AssetAssignmentResponseDTO toResponseDTO(AssetAssignment assignment) {

        if (assignment == null) {
            return null;
        }

        return AssetAssignmentResponseDTO.builder()
                .assignmentId(assignment.getAssignmentId())

                .employeeId(assignment.getEmployee().getEmployeeId())
                .employeeCode(assignment.getEmployee().getEmployeeCode())
                .employeeName(getEmployeeFullName(assignment.getEmployee()))

                .assetId(assignment.getAsset().getId())
                .assetCode(assignment.getAsset().getAssetCode())
                .assetName(assignment.getAsset().getAssetName())

                .requestId(assignment.getRequest().getRequestId())
                .requestType(assignment.getRequest().getRequestType())

                .assignedDate(assignment.getAssignedDate())
                .expectedReturnDate(assignment.getExpectedReturnDate())
                .returnedDate(assignment.getReturnedDate())

                .status(assignment.getStatus())
                .assignedBy(assignment.getAssignedBy())
                .comments(assignment.getComments())

                .build();
    }

    public List<AssetAssignmentResponseDTO> toResponseDTOList(
            List<AssetAssignment> assignments) {

        if (assignments == null) {
            return Collections.emptyList();
        }

        return assignments.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    private String getEmployeeFullName(Employee employee) {

        if (employee == null) {
            return null;
        }

        String first =
                employee.getFirstName() == null ? "" : employee.getFirstName();

        String last =
                employee.getLastName() == null ? "" : employee.getLastName();

        return (first + " " + last).trim();
    }
}