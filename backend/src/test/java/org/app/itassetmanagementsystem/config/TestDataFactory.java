package org.app.itassetmanagementsystem.config;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.builder.AssetBuilder;
import org.app.itassetmanagementsystem.enums.*;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.model.AssetAssignment;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.model.Request;
import org.app.itassetmanagementsystem.repository.AssetAssignmentRepository;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.repository.RequestRepository;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class TestDataFactory {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AssetRepository assetRepository;
    @Autowired
    private AssetAssignmentRepository assignmentRepository;

    @Autowired
    private RequestRepository requestRepository;

    // ==========================================================
    // Asset Factory
    // ==========================================================

    private static int assetCounter = 1;

    public Asset createAsset() {

        Asset asset = AssetBuilder.standardLaptop();

        asset.setAssetCode(
                "AST_TEST_" + assetCounter);

        asset.setSerialNumber(
                "SERIAL_TEST_" + assetCounter);

        assetCounter++;

        return assetRepository.save(asset);
    }

    public Asset createAssignedAsset() {

        Asset asset = createAsset();

        asset.setStatus(AssetStatus.ASSIGNED);

        return assetRepository.save(asset);
    }


    public Asset createAssignedAsset(Employee employee) {

        Asset asset = createAsset();

        asset.setStatus(AssetStatus.ASSIGNED);

        asset = assetRepository.save(asset);

        Request request =
                Request.builder()

                        .employee(employee)

                        .asset(asset)

                        .requestType(RequestType.NEW_ASSET)

                        .status(RequestStatus.COMPLETED)

                        .reason("Test Assignment")

                        .createdAt(LocalDateTime.now())

                        .updatedAt(LocalDateTime.now())

                        .build();

        request = requestRepository.save(request);

        AssetAssignment assignment =
                AssetAssignment.builder()

                        .employee(employee)

                        .asset(asset)

                        .request(request)

                        .assignedDate(LocalDate.now())

                        .status(AssignmentStatus.ACTIVE)

                        .assignedBy("Admin")

                        .comments("Test Assignment")

                        .build();

        assignmentRepository.save(assignment);

        return asset;
    }


    public Asset createDamagedAsset() {

        Asset asset = createAsset();

        asset.setStatus(AssetStatus.DAMAGED);

        return assetRepository.save(asset);
    }

    // ==========================================================
    // Employee Factory
    // ==========================================================

    public Employee createAdmin() {

        Employee existing = employeeRepository
                .findByEmail(TestConstants.ADMIN_EMAIL)
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        Employee admin = Employee.builder()
                .employeeCode(TestConstants.ADMIN_CODE)
                .firstName(TestConstants.ADMIN_FIRST_NAME)
                .lastName(TestConstants.ADMIN_LAST_NAME)
                .email(TestConstants.ADMIN_EMAIL)
                .password(passwordEncoder.encode(TestConstants.ADMIN_PASSWORD))
                .department(TestConstants.IT_DEPARTMENT)
                .designation(TestConstants.ADMIN_DESIGNATION)
                .role(Role.ADMIN)
                .status(EmployeeStatus.ACTIVE)
                .build();

        return employeeRepository.save(admin);
    }

    public Employee createManager(Employee admin) {

        Employee existing = employeeRepository
                .findByEmail(TestConstants.MANAGER_EMAIL)
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        Employee manager = Employee.builder()
                .employeeCode(TestConstants.MANAGER_CODE)
                .firstName(TestConstants.MANAGER_FIRST_NAME)
                .lastName(TestConstants.MANAGER_LAST_NAME)
                .email(TestConstants.MANAGER_EMAIL)
                .password(passwordEncoder.encode(TestConstants.MANAGER_PASSWORD))
                .department(TestConstants.IT_DEPARTMENT)
                .designation(TestConstants.MANAGER_DESIGNATION)
                .role(Role.MANAGER)
                .status(EmployeeStatus.ACTIVE)
                .manager(admin)
                .build();

        return employeeRepository.save(manager);
    }

    public Employee createManager() {

        return createManager(createAdmin());
    }

    public Employee createEmployee(Employee manager) {

        Employee existing = employeeRepository
                .findByEmail(TestConstants.EMPLOYEE_EMAIL)
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        Employee employee = Employee.builder()
                .employeeCode(TestConstants.EMPLOYEE_CODE)
                .firstName(TestConstants.EMPLOYEE_FIRST_NAME)
                .lastName(TestConstants.EMPLOYEE_LAST_NAME)
                .email(TestConstants.EMPLOYEE_EMAIL)
                .password(passwordEncoder.encode(TestConstants.EMPLOYEE_PASSWORD))
                .department(TestConstants.IT_DEPARTMENT)
                .designation(TestConstants.EMPLOYEE_DESIGNATION)
                .role(Role.EMPLOYEE)
                .status(EmployeeStatus.ACTIVE)
                .manager(manager)
                .build();

        return employeeRepository.save(employee);
    }

    public Employee createEmployee() {

        return createEmployee(createManager());
    }

    public Employee createAnotherEmployee(Employee manager) {

        Employee existing = employeeRepository
                .findByEmail("another@company.com")
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        Employee employee = Employee.builder()
                .employeeCode("EMP999")
                .firstName("Another")
                .lastName("Employee")
                .email("another@company.com")
                .password(passwordEncoder.encode("Password@123"))
                .department(TestConstants.IT_DEPARTMENT)
                .designation(TestConstants.EMPLOYEE_DESIGNATION)
                .role(Role.EMPLOYEE)
                .status(EmployeeStatus.ACTIVE)
                .manager(manager)
                .build();

        return employeeRepository.save(employee);
    }

    public Employee createAnotherManager() {

        Employee existing = employeeRepository
                .findByEmail("manager2@company.com")
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        Employee manager = Employee.builder()
                .employeeCode("MGR002")
                .firstName("Rohit")
                .lastName("Verma")
                .email("manager2@company.com")
                .password(passwordEncoder.encode("Manager@123"))
                .department(TestConstants.IT_DEPARTMENT)
                .designation(TestConstants.MANAGER_DESIGNATION)
                .role(Role.MANAGER)
                .status(EmployeeStatus.ACTIVE)
                .manager(createAdmin())
                .build();

        return employeeRepository.save(manager);
    }
}