package org.app.itassetmanagementsystem.mapper;

import org.app.itassetmanagementsystem.dto.request.EmployeeRequestDTO;
import org.app.itassetmanagementsystem.dto.response.EmployeeResponseDTO;
import org.app.itassetmanagementsystem.model.Employee;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmployeeMapper {

    public Employee toEntity(EmployeeRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        return Employee.builder()
                .employeeCode(dto.getEmployeeCode())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .phone(dto.getPhone())
                .department(dto.getDepartment())
                .designation(dto.getDesignation())
                .joiningDate(dto.getJoiningDate())
                .role(dto.getRole())
                .status(dto.getStatus())
                // Manager is intentionally NOT mapped here.
                // It is resolved in the Service layer using managerId.
                .build();
    }

    public EmployeeResponseDTO toResponseDTO(Employee employee) {

        if (employee == null) {
            return null;
        }


        return EmployeeResponseDTO.builder()
                .employeeId(employee.getEmployeeId())
                .employeeCode(employee.getEmployeeCode())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .department(employee.getDepartment())
                .designation(employee.getDesignation())
                .joiningDate(employee.getJoiningDate())
                .role(employee.getRole())
                .status(employee.getStatus())

                .managerId(
                        employee.getManager() != null
                                ? employee.getManager().getEmployeeId()
                                : null)

                .managerName(
                        getEmployeeFullName(employee.getManager()))

                .build();
    }

    public List<EmployeeResponseDTO> toResponseDTOList(List<Employee> employees) {

        return employees.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public void updateEntity(EmployeeRequestDTO dto, Employee employee) {

        if (dto == null || employee == null) {
            return;
        }

        employee.setEmployeeCode(dto.getEmployeeCode());
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setPassword(dto.getPassword());
        employee.setPhone(dto.getPhone());
        employee.setDepartment(dto.getDepartment());
        employee.setDesignation(dto.getDesignation());
        employee.setJoiningDate(dto.getJoiningDate());
        employee.setRole(dto.getRole());
        employee.setStatus(dto.getStatus());

        // Manager is intentionally updated in the Service layer.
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