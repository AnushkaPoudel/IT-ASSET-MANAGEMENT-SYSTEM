package org.app.itassetmanagementsystem.controller;

import jakarta.validation.Valid;
import org.app.itassetmanagementsystem.dto.request.EmployeeRequestDTO;
import org.app.itassetmanagementsystem.dto.response.EmployeeResponseDTO;
import org.app.itassetmanagementsystem.mapper.EmployeeMapper;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeMapper employeeMapper;

    public EmployeeController(
            EmployeeService employeeService,
            EmployeeMapper employeeMapper) {

        this.employeeService = employeeService;
        this.employeeMapper = employeeMapper;
    }

    @PostMapping
    public ResponseEntity<EmployeeResponseDTO> saveEmployee(
            @Valid @RequestBody EmployeeRequestDTO employeeRequestDTO) {

        Employee employee = employeeMapper.toEntity(employeeRequestDTO);

        assignManager(
                employee,
                employeeRequestDTO.getManagerId());

        Employee savedEmployee = employeeService.saveEmployee(employee);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeMapper.toResponseDTO(savedEmployee));
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {

        return ResponseEntity.ok(
                employeeMapper.toResponseDTOList(
                        employeeService.getAllEmployees()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(
            @PathVariable Long id) {

        Employee employee = employeeService.getEmployeeById(id);

        return ResponseEntity.ok(
                employeeMapper.toResponseDTO(employee));
    }

    @GetMapping("/managers")
    public ResponseEntity<List<EmployeeResponseDTO>> getManagers() {

        return ResponseEntity.ok(
                employeeMapper.toResponseDTOList(
                        employeeService.getManagers()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO employeeRequestDTO) {

        Employee employee = employeeMapper.toEntity(employeeRequestDTO);

        assignManager(
                employee,
                employeeRequestDTO.getManagerId());

        Employee updatedEmployee =
                employeeService.updateEmployee(id, employee);

        return ResponseEntity.ok(
                employeeMapper.toResponseDTO(updatedEmployee));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable Long id) {

        employeeService.deleteEmployee(id);

        return ResponseEntity.noContent().build();
    }

    private void assignManager(
            Employee employee,
            Long managerId) {

        if (managerId == null) {
            return;
        }

        Employee manager =
                employeeService.getEmployeeById(managerId);

        employee.setManager(manager);
    }
}