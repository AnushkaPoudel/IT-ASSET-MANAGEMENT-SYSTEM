package org.app.itassetmanagementsystem.config;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.enums.AssetStatus;
import org.app.itassetmanagementsystem.enums.EmployeeStatus;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.app.itassetmanagementsystem.util.constants.TestConstants;
import org.app.itassetmanagementsystem.builder.AssetBuilder;
import org.app.itassetmanagementsystem.model.Asset;
import org.app.itassetmanagementsystem.repository.AssetRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestDataFactory {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AssetRepository assetRepository;

    public Asset createAsset() {

        return assetRepository
                .findByAssetCode(TestConstants.ASSET_CODE)
                .orElseGet(() ->
                        assetRepository.save(
                                AssetBuilder.standardLaptop()));
    }

    private static int assetCounter = 1;

    public Asset createAssignedAsset() {

        Asset asset = AssetBuilder.standardLaptop();

        asset.setAssetCode(
                "AST_TEST_" + assetCounter);

        asset.setSerialNumber(
                "SERIAL_TEST_" + assetCounter);

        assetCounter++;

        asset.setStatus(AssetStatus.ASSIGNED);

        return assetRepository.save(asset);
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

        Employee admin = createAdmin();

        return createManager(admin);
    }

    public Asset createDamagedAsset() {

        Asset asset = createAsset();

        asset.setStatus(AssetStatus.DAMAGED);

        return assetRepository.save(asset);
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

        Employee manager = createManager();

        return createEmployee(manager);
    }
    public Employee createAnotherManager() {

        Employee existing =
                employeeRepository
                        .findByEmail("manager2@company.com")
                        .orElse(null);

        if (existing != null) {
            return existing;
        }

        Employee admin =
                createAdmin();

        Employee manager =
                Employee.builder()
                        .employeeCode("MGR002")
                        .firstName("Rohit")
                        .lastName("Verma")
                        .email("manager2@company.com")
                        .password(passwordEncoder.encode("Manager@123"))
                        .department("IT")
                        .designation("IT Manager")
                        .role(Role.MANAGER)
                        .status(EmployeeStatus.ACTIVE)
                        .manager(admin)
                        .build();

        return employeeRepository.save(manager);
    }
}