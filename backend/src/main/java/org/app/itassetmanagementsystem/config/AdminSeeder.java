package org.app.itassetmanagementsystem.config;

import lombok.RequiredArgsConstructor;
import org.app.itassetmanagementsystem.enums.EmployeeStatus;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (employeeRepository.existsByEmail("admin@itasset.com")) {
            return;
        }

        Employee admin = Employee.builder()
                .employeeCode("ADMIN001")
                .firstName("System")
                .lastName("Administrator")
                .email("admin@itasset.com")
                .password(passwordEncoder.encode("Admin@123"))
                .department("IT")
                .designation("System Administrator")
                .joiningDate(LocalDate.now())
                .role(Role.ADMIN)
                .status(EmployeeStatus.ACTIVE)
                .manager(null)
                .build();

        employeeRepository.save(admin);

        System.out.println();
        System.out.println("==========================================");
        System.out.println(" Default Admin Created Successfully");
        System.out.println(" Email    : admin@itasset.com");
        System.out.println(" Password : Admin@123");
        System.out.println("==========================================");
        System.out.println();
    }
}