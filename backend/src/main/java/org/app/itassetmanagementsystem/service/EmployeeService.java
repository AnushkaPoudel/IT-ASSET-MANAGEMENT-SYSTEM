package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.model.Employee;

import java.util.List;

public interface EmployeeService {

    Employee saveEmployee(Employee employee);

    List<Employee> getAllEmployees();

    Employee getEmployeeById(Long id);

    Employee updateEmployee(Long id, Employee employee);

    void deleteEmployee(Long id);

    /**
     * Returns all employees having MANAGER role.
     */
    List<Employee> getManagers();
}