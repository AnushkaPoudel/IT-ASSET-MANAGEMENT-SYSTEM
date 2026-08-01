package org.app.itassetmanagementsystem.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.app.itassetmanagementsystem.enums.EmployeeStatus;
import org.app.itassetmanagementsystem.enums.Role;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRequestDTO {

    @NotBlank(message = "Employee code is required.")
    private String employeeCode;

    @NotBlank(message = "First name is required.")
    private String firstName;

    private String lastName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Invalid email format.")
    private String email;

    private String phone;

    @NotBlank(message = "Department is required.")
    private String department;

    @NotBlank(message = "Designation is required.")
    private String designation;

    private LocalDate joiningDate;

    private Role role;

    private EmployeeStatus status;

    /**
     * Manager selected while creating/updating an employee.
     * Null means the employee does not report to anyone
     * (e.g. CEO, Admin or top-level Manager).
     */
    private Long managerId;
}