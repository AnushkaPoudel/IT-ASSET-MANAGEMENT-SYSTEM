package org.app.itassetmanagementsystem.repository;

import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // ==========================================================
    // Existing Validations
    // ==========================================================

    boolean existsByEmail(String email);

    boolean existsByEmployeeCode(String employeeCode);

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByEmployeeCode(String employeeCode);

    // ==========================================================
    // Manager Hierarchy
    // ==========================================================

    /**
     * Returns all employees having the specified role.
     * Used for Manager/Admin dropdowns.
     */
    List<Employee> findByRole(Role role);

    /**
     * Returns all employees reporting to a specific manager.
     */
    List<Employee> findByManagerEmployeeId(Long managerId);

    /**
     * Checks whether a manager currently has employees
     * reporting to them.
     */
    boolean existsByManagerEmployeeId(Long managerId);

    long countByRole(Role role);

    long count();

}