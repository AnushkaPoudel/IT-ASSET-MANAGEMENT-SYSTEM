package org.app.itassetmanagementsystem.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
    @Size(max = 50)
    private String employeeCode;

    @NotBlank(message = "First name is required.")
    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Invalid email format.")
    private String email;

    @NotBlank(message = "Password is required.")
    @Size(min = 8, max = 100,
            message = "Password must be between 8 and 100 characters.")
    private String password;

    @Size(max = 15)
    private String phone;

    @NotBlank(message = "Department is required.")
    @Size(max = 50)
    private String department;

    @NotBlank(message = "Designation is required.")
    @Size(max = 50)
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