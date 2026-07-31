package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.exception.DuplicateResourceException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public Employee saveEmployee(Employee employee) {

        validateDuplicateEmployee(employee);

        return employeeRepository.save(employee);
    }

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee getEmployeeById(Long id) {

        return getEmployeeByIdOrThrow(id);
    }

    @Override
    @Transactional
    public Employee updateEmployee(Long id, Employee employee) {

        Employee existingEmployee = getEmployeeByIdOrThrow(id);

        validateDuplicateEmployeeForUpdate(id, employee);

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

        return employeeRepository.save(existingEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {

        Employee employee = getEmployeeByIdOrThrow(id);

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
}