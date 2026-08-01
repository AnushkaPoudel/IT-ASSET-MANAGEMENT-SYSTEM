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

        Employee employee = request.getEmployee();
        Asset asset = request.getAsset();

        return RequestResponseDTO.builder()

                // Request
                .requestId(request.getRequestId())
                .requestType(request.getRequestType())
                .status(request.getStatus())
                .priority(request.getPriority())
                .reason(request.getReason())
                .managerComments(request.getManagerComments())

                // Employee
                .employeeId(
                        employee != null
                                ? employee.getEmployeeId()
                                : null)
                .employeeCode(
                        employee != null
                                ? employee.getEmployeeCode()
                                : null)
                .employeeName(
                        getEmployeeFullName(employee))

                // Asset
                .assetId(
                        asset != null
                                ? asset.getId()
                                : null)
                .assetCode(
                        asset != null
                                ? asset.getAssetCode()
                                : null)
                .assetName(
                        asset != null
                                ? asset.getAssetName()
                                : null)
                .requestedCategory(request.getRequestedCategory())

                // Audit
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())

                .build();
    }

    public List<RequestResponseDTO> toResponseDTOList(
            List<Request> requests) {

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

        String firstName =
                employee.getFirstName() == null
                        ? ""
                        : employee.getFirstName();

        String lastName =
                employee.getLastName() == null
                        ? ""
                        : employee.getLastName();

        return (firstName + " " + lastName).trim();
    }
}