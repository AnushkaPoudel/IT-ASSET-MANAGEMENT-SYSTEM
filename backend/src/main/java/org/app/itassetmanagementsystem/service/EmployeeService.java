package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.model.Employee;

import java.util.List;

public interface EmployeeService {

    Employee saveEmployee(
            Employee employee,
            Long managerId);

    List<Employee> getAllEmployees();

    Employee getEmployeeById(Long id);

    Employee updateEmployee(
            Long id,
            Employee employee,
            Long managerId);

    void deleteEmployee(Long id);

    List<Employee> getManagers();
}