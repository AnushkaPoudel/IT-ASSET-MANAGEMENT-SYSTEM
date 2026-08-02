package org.app.itassetmanagementsystem.service;

import org.app.itassetmanagementsystem.enums.EmployeeStatus;
import org.app.itassetmanagementsystem.enums.Role;
import org.app.itassetmanagementsystem.exception.DuplicateResourceException;
import org.app.itassetmanagementsystem.exception.EmployeeNotFoundException;
import org.app.itassetmanagementsystem.exception.EmployeeOperationNotAllowedException;
import org.app.itassetmanagementsystem.model.Employee;
import org.app.itassetmanagementsystem.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private Employee manager;

    @BeforeEach
    void setUp() {

        manager = Employee.builder()
                .employeeId(2L)
                .employeeCode("MGR001")
                .firstName("Rahul")
                .role(Role.MANAGER)
                .status(EmployeeStatus.ACTIVE)
                .build();

        employee = Employee.builder()
                .employeeId(1L)
                .employeeCode("EMP001")
                .firstName("Amit")
                .lastName("Kumar")
                .email("amit@company.com")
                .password("password123")
                .phone("9999999999")
                .department("IT")
                .designation("Developer")
                .joiningDate(LocalDate.now())
                .role(Role.EMPLOYEE)
                .status(EmployeeStatus.ACTIVE)
                .build();
    }

    // ==========================================================
    // Save Employee
    // ==========================================================

    @Test
    void shouldSaveEmployeeSuccessfully() {

        when(employeeRepository.existsByEmail(employee.getEmail()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(employee.getEmployeeCode()))
                .thenReturn(false);

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.of(manager));

        when(passwordEncoder.encode("password123"))
                .thenReturn("ENCODED");

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(i -> i.getArgument(0));

        Employee saved =
                employeeService.saveEmployee(
                        employee,
                        2L);

        assertNotNull(saved);

        assertEquals(
                manager,
                saved.getManager());

        assertEquals(
                "ENCODED",
                saved.getPassword());
    }

    @Test
    void shouldRejectDuplicateEmail() {

        when(employeeRepository.existsByEmail(
                employee.getEmail()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> employeeService.saveEmployee(
                        employee,
                        2L));
    }

    @Test
    void shouldRejectDuplicateEmployeeCode() {

        when(employeeRepository.existsByEmail(
                employee.getEmail()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(
                employee.getEmployeeCode()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> employeeService.saveEmployee(
                        employee,
                        2L));
    }

    @Test
    void shouldThrowWhenManagerNotFound() {

        when(employeeRepository.existsByEmail(any()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(any()))
                .thenReturn(false);

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.saveEmployee(
                        employee,
                        2L));
    }

    @Test
    void shouldRejectEmployeeWithoutManager() {

        when(employeeRepository.existsByEmail(any()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(any()))
                .thenReturn(false);

        assertThrows(
                EmployeeOperationNotAllowedException.class,
                () -> employeeService.saveEmployee(
                        employee,
                        null));
    }

    @Test
    void shouldAllowAdminWithoutManager() {

        employee.setRole(Role.ADMIN);

        when(employeeRepository.existsByEmail(any()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(any()))
                .thenReturn(false);

        when(passwordEncoder.encode(any()))
                .thenReturn("ENCODED");

        when(employeeRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Employee saved =
                employeeService.saveEmployee(
                        employee,
                        null);

        assertNull(saved.getManager());
    }

    @Test
    void shouldRejectSelfManager() {

        employee.setEmployeeId(1L);

        Employee self =
                Employee.builder()
                        .employeeId(1L)
                        .role(Role.MANAGER)
                        .build();

        when(employeeRepository.existsByEmail(any()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(any()))
                .thenReturn(false);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(self));

        assertThrows(
                EmployeeOperationNotAllowedException.class,
                () -> employeeService.saveEmployee(
                        employee,
                        1L));
    }

    @Test
    void shouldRejectManagerWithEmployeeRole() {

        Employee invalidManager =
                Employee.builder()
                        .employeeId(2L)
                        .role(Role.EMPLOYEE)
                        .build();

        when(employeeRepository.existsByEmail(any()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(any()))
                .thenReturn(false);

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.of(invalidManager));

        assertThrows(
                EmployeeOperationNotAllowedException.class,
                () -> employeeService.saveEmployee(
                        employee,
                        2L));
    }

    @Test
    void shouldEncodePasswordBeforeSaving() {

        when(employeeRepository.existsByEmail(any()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(any()))
                .thenReturn(false);

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.of(manager));

        when(passwordEncoder.encode(any()))
                .thenReturn("HASH");

        when(employeeRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        employeeService.saveEmployee(
                employee,
                2L);

        verify(passwordEncoder)
                .encode("password123");
    }

    @Test
    void shouldPersistEncodedPassword() {

        when(employeeRepository.existsByEmail(any()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(any()))
                .thenReturn(false);

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.of(manager));

        when(passwordEncoder.encode(any()))
                .thenReturn("HASH");

        when(employeeRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        employeeService.saveEmployee(
                employee,
                2L);

        ArgumentCaptor<Employee> captor =
                ArgumentCaptor.forClass(Employee.class);

        verify(employeeRepository)
                .save(captor.capture());

        assertEquals(
                "HASH",
                captor.getValue().getPassword());
    }

    @Test
    void shouldPersistAssignedManager() {

        when(employeeRepository.existsByEmail(any()))
                .thenReturn(false);

        when(employeeRepository.existsByEmployeeCode(any()))
                .thenReturn(false);

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.of(manager));

        when(passwordEncoder.encode(any()))
                .thenReturn("HASH");

        when(employeeRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        employeeService.saveEmployee(
                employee,
                2L);

        ArgumentCaptor<Employee> captor =
                ArgumentCaptor.forClass(Employee.class);

        verify(employeeRepository)
                .save(captor.capture());

        assertEquals(
                manager,
                captor.getValue().getManager());
    }
    // ==========================================================
// Get Employee
// ==========================================================

    @Test
    void shouldGetEmployeeById() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        Employee found =
                employeeService.getEmployeeById(1L);

        assertEquals(
                employee,
                found);
    }

    @Test
    void shouldThrowWhenEmployeeDoesNotExist() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(1L));
    }

// ==========================================================
// Get All Employees
// ==========================================================

    @Test
    void shouldReturnAllEmployees() {

        when(employeeRepository.findAll())
                .thenReturn(List.of(employee, manager));

        List<Employee> result =
                employeeService.getAllEmployees();

        assertEquals(
                2,
                result.size());
    }

    @Test
    void shouldReturnEmptyEmployeeList() {

        when(employeeRepository.findAll())
                .thenReturn(List.of());

        assertTrue(
                employeeService.getAllEmployees().isEmpty());
    }

// ==========================================================
// Get Managers
// ==========================================================

    @Test
    void shouldReturnManagers() {

        when(employeeRepository.findByRole(Role.MANAGER))
                .thenReturn(List.of(manager));

        List<Employee> result =
                employeeService.getManagers();

        assertEquals(
                1,
                result.size());

        assertEquals(
                Role.MANAGER,
                result.get(0).getRole());
    }

    @Test
    void shouldReturnNoManagers() {

        when(employeeRepository.findByRole(Role.MANAGER))
                .thenReturn(List.of());

        assertTrue(
                employeeService.getManagers().isEmpty());
    }

// ==========================================================
// Delete Employee
// ==========================================================

    @Test
    void shouldDeleteEmployeeSuccessfully() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.existsByManagerEmployeeId(1L))
                .thenReturn(false);

        employeeService.deleteEmployee(1L);

        verify(employeeRepository)
                .delete(employee);
    }

    @Test
    void shouldRejectDeletingManagerWithSubordinates() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.existsByManagerEmployeeId(1L))
                .thenReturn(true);

        assertThrows(
                EmployeeOperationNotAllowedException.class,
                () -> employeeService.deleteEmployee(1L));
    }

    @Test
    void shouldRejectDeletingUnknownEmployee() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.deleteEmployee(1L));
    }

// ==========================================================
// Update Employee
// ==========================================================

    @Test
    void shouldUpdateEmployeeSuccessfully() {

        Employee updated =
                Employee.builder()
                        .employeeCode("EMP001")
                        .firstName("Updated")
                        .lastName("User")
                        .email("amit@company.com")
                        .password("newpassword")
                        .phone("8888888888")
                        .department("Engineering")
                        .designation("Senior Developer")
                        .joiningDate(employee.getJoiningDate())
                        .role(Role.EMPLOYEE)
                        .status(EmployeeStatus.ACTIVE)
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmail(updated.getEmail()))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmployeeCode(updated.getEmployeeCode()))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.of(manager));

        when(passwordEncoder.encode(any()))
                .thenReturn("UPDATED_PASSWORD");

        when(employeeRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Employee result =
                employeeService.updateEmployee(
                        1L,
                        updated,
                        2L);

        assertEquals(
                "Updated",
                result.getFirstName());

        assertEquals(
                "UPDATED_PASSWORD",
                result.getPassword());

        assertEquals(
                manager,
                result.getManager());
    }

    @Test
    void shouldNotEncodePasswordWhenBlank() {

        Employee updated =
                Employee.builder()
                        .employeeCode(employee.getEmployeeCode())
                        .firstName(employee.getFirstName())
                        .lastName(employee.getLastName())
                        .email(employee.getEmail())
                        .password("")
                        .phone(employee.getPhone())
                        .department(employee.getDepartment())
                        .designation(employee.getDesignation())
                        .joiningDate(employee.getJoiningDate())
                        .role(employee.getRole())
                        .status(employee.getStatus())
                        .build();

        employee.setPassword("OLD_PASSWORD");

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmail(updated.getEmail()))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmployeeCode(updated.getEmployeeCode()))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.of(manager));

        when(employeeRepository.save(any()))
                .thenAnswer(i -> i.getArgument(0));

        Employee result =
                employeeService.updateEmployee(
                        1L,
                        updated,
                        2L);

        verify(passwordEncoder,
                never()).encode(any());

        assertEquals(
                "OLD_PASSWORD",
                result.getPassword());
    }

    @Test
    void shouldRejectUpdateWithDuplicateEmail() {

        Employee duplicate =
                Employee.builder()
                        .employeeId(99L)
                        .email("amit@company.com")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmail("amit@company.com"))
                .thenReturn(Optional.of(duplicate));

        assertThrows(
                DuplicateResourceException.class,
                () -> employeeService.updateEmployee(
                        1L,
                        employee,
                        2L));
    }

    @Test
    void shouldRejectUpdateWithDuplicateEmployeeCode() {

        Employee duplicate =
                Employee.builder()
                        .employeeId(99L)
                        .employeeCode("EMP001")
                        .build();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmail(employee.getEmail()))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmployeeCode(employee.getEmployeeCode()))
                .thenReturn(Optional.of(duplicate));

        assertThrows(
                DuplicateResourceException.class,
                () -> employeeService.updateEmployee(
                        1L,
                        employee,
                        2L));
    }
}