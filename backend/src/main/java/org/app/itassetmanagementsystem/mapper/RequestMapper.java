package org.app.itassetmanagementsystem.mapper;

import org.app.itassetmanagementsystem.dto.response.RequestResponseDTO;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RequestMapper {

    public RequestResponseDTO toResponseDTO(Request request) {

        if (request == null) {
            return null;
        }

        final Employee employee = request.getEmployee();
        final Asset asset = request.getAsset();

        return RequestResponseDTO.builder()
                .requestId(request.getRequestId())

                // Employee Information
                .employeeId(employee != null ? employee.getEmployeeId() : null)
                .employeeCode(employee != null ? employee.getEmployeeCode() : null)
                .employeeName(getEmployeeFullName(employee))

                // Asset Information
                .assetId(asset != null ? asset.getId() : null)
                .assetCode(asset != null ? asset.getAssetCode() : null)
                .assetName(asset != null ? asset.getAssetName() : null)
                .requestedCategory(request.getRequestedCategory())

                // Request Information
                .requestType(request.getRequestType())
                .status(request.getStatus())
                .priority(request.getPriority())
                .reason(request.getReason())
                .managerComments(request.getManagerComments())

                // Audit Information
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())

                .build();
    }

    public List<RequestResponseDTO> toResponseDTOList(List<Request> requests) {

        if (requests == null) {
            return List.of();
        }

        return requests.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private String getEmployeeFullName(Employee employee) {

        if (employee == null) {
            return null;
        }

        String firstName = employee.getFirstName() == null
                ? ""
                : employee.getFirstName();

        String lastName = employee.getLastName() == null
                ? ""
                : employee.getLastName();

        return (firstName + " " + lastName).trim();
    }
}