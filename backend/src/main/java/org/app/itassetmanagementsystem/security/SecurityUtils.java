package org.app.itassetmanagementsystem.security;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final EmployeeRepository employeeRepository;

    /**
     * Returns the authenticated employee.
     */
    public Employee getCurrentEmployee() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        String email = authentication.getName();

        return employeeRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Authenticated employee not found."));
    }

    /**
     * Returns the authenticated employee ID.
     */
    public Long getCurrentEmployeeId() {

        return getCurrentEmployee()
                .getEmployeeId();
    }

    /**
     * Returns true if the authenticated user is an Admin.
     */
    public boolean isAdmin() {

        return getCurrentEmployee()
                .getRole() == Role.ADMIN;
    }

    /**
     * Returns true if the authenticated user is a Manager.
     */
    public boolean isManager() {

        return getCurrentEmployee()
                .getRole() == Role.MANAGER;
    }

    /**
     * Returns true if the authenticated user is an Employee.
     */
    public boolean isEmployee() {

        return getCurrentEmployee()
                .getRole() == Role.EMPLOYEE;
    }
}