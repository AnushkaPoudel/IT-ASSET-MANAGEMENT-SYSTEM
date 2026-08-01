package org.app.itassetmanagementsystem.dto.response;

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
public class EmployeeResponseDTO {

    private Long employeeId;

    private String employeeCode;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private String department;

    private String designation;

    private LocalDate joiningDate;

    private Role role;

    private EmployeeStatus status;

    /**
     * Manager details returned for frontend display.
     * These fields eliminate the need for an additional API
     * call just to fetch manager information.
     */
    private Long managerId;

    private String managerName;

}