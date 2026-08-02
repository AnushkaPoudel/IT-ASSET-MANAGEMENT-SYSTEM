package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.exception.DuplicateResourceException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.exception.EmployeeOperationNotAllowedException;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder) {

        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Employee saveEmployee(
            Employee employee,
            Long managerId) {

        validateDuplicateEmployee(employee);

        Employee manager = resolveManager(managerId);

        employee.setManager(manager);

        validateManagerHierarchy(employee);

        employee.setPassword(
                passwordEncoder.encode(employee.getPassword()));

        return employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getManagers() {

        return employeeRepository.findByRole(Role.MANAGER);
    }

    @Override
    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {
        return getEmployeeByIdOrThrow(id);
    }

    @Override
    @Transactional
    public Employee updateEmployee(
            Long id,
            Employee employee,
            Long managerId) {

        Employee existingEmployee =
                getEmployeeByIdOrThrow(id);

        // ==========================================================
        // IMPORTANT:
        // Preserve the employee ID before validation so that
        // business-rule checks (like self-manager validation)
        // work correctly during updates.
        // ==========================================================

        employee.setEmployeeId(id);

        validateDuplicateEmployeeForUpdate(id, employee);

        Employee manager = resolveManager(managerId);

        employee.setManager(manager);

        validateManagerHierarchy(employee);

        existingEmployee.setEmployeeCode(employee.getEmployeeCode());
        existingEmployee.setFirstName(employee.getFirstName());
        existingEmployee.setLastName(employee.getLastName());
        existingEmployee.setEmail(employee.getEmail());
        existingEmployee.setPhone(employee.getPhone());
        existingEmployee.setDepartment(employee.getDepartment());
        existingEmployee.setDesignation(employee.getDesignation());
        existingEmployee.setJoiningDate(employee.getJoiningDate());
        existingEmployee.setRole(employee.getRole());
        existingEmployee.setStatus(employee.getStatus());
        existingEmployee.setManager(manager);

        if (employee.getPassword() != null &&
                !employee.getPassword().isBlank()) {

            existingEmployee.setPassword(
                    passwordEncoder.encode(employee.getPassword()));
        }

        return employeeRepository.save(existingEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {

        Employee employee = getEmployeeByIdOrThrow(id);

        if (employeeRepository.existsByManagerEmployeeId(id)) {
            throw new EmployeeOperationNotAllowedException(
                    "Cannot delete employee because other employees are assigned to this manager.");
        }

        employeeRepository.delete(employee);
    }

    private Employee getEmployeeByIdOrThrow(Long id) {

        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(id));
    }

    private void validateDuplicateEmployee(Employee employee) {

        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new DuplicateResourceException("Employee email already exists.");
        }

        if (employeeRepository.existsByEmployeeCode(employee.getEmployeeCode())) {
            throw new DuplicateResourceException("Employee code already exists.");
        }
    }

    private void validateDuplicateEmployeeForUpdate(Long id, Employee employee) {

        employeeRepository.findByEmail(employee.getEmail())
                .ifPresent(existingEmployee -> {
                    if (!existingEmployee.getEmployeeId().equals(id)) {
                        throw new DuplicateResourceException("Employee email already exists.");
                    }
                });

        employeeRepository.findByEmployeeCode(employee.getEmployeeCode())
                .ifPresent(existingEmployee -> {
                    if (!existingEmployee.getEmployeeId().equals(id)) {
                        throw new DuplicateResourceException("Employee code already exists.");
                    }
                });
    }

    private Employee resolveManager(Long managerId) {

        if (managerId == null) {
            return null;
        }

        return getEmployeeByIdOrThrow(managerId);
    }

    /**
     * Validates the employee-manager relationship.
     */
    private void validateManagerHierarchy(Employee employee) {

        Employee manager = employee.getManager();

        if (manager == null) {

            if (employee.getRole() == Role.EMPLOYEE) {
                throw new EmployeeOperationNotAllowedException(
                        "Every employee must be assigned to a manager.");
            }

            return;
        }

        if (employee.getEmployeeId() != null &&
                employee.getEmployeeId().equals(manager.getEmployeeId())) {

            throw new EmployeeOperationNotAllowedException(
                    "An employee cannot be their own manager.");
        }

        if (manager.getRole() != Role.MANAGER &&
                manager.getRole() != Role.ADMIN) {

            throw new EmployeeOperationNotAllowedException(
                    "Assigned manager must have MANAGER or ADMIN role.");
        }
    }
}