package org.app.itassetmanagementsystem.mapper;

import org.app.itassetmanagementsystem.dto.response.AssetAssignmentResponseDTO;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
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

        Employee employee = assignment.getEmployee();
        Asset asset = assignment.getAsset();
        Request request = assignment.getRequest();

        return AssetAssignmentResponseDTO.builder()
                .assignmentId(assignment.getAssignmentId())

                // Employee
                .employeeId(employee != null ? employee.getEmployeeId() : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .employeeName(getEmployeeFullName(employee))

                // Asset
                .assetId(asset != null ? asset.getId() : null)
                .assetCode(asset != null ? asset.getAssetCode() : null)
                .assetName(asset != null ? asset.getAssetName() : null)

                // Request
                .requestId(request != null ? request.getRequestId() : null)
                .requestType(request != null ? request.getRequestType() : null)

                // Assignment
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