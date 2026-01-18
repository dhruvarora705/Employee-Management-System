package com.employee.management.repository;

import com.employee.management.entity.Department;
import com.employee.management.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private Department department;
    private Employee employee;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setDepartmentName("Engineering");
        department.setLocation("Building A");
        department = departmentRepository.save(department);

        employee = new Employee();
        employee.setFullName("John Doe");
        employee.setEmail("john@example.com");
        employee.setDepartment(department);
        employee.setSalary(new BigDecimal("50000"));
        employee.setJoiningDate(LocalDate.now());
    }

    @Test
    void saveEmployee_ShouldPersistEmployee() {
        // Act
        Employee savedEmployee = employeeRepository.save(employee);

        // Assert
        assertNotNull(savedEmployee.getEmployeeId());
        assertEquals("John Doe", savedEmployee.getFullName());
        assertEquals("john@example.com", savedEmployee.getEmail());
    }

    @Test
    void findByEmail_WhenExists_ShouldReturnEmployee() {
        // Arrange
        employeeRepository.save(employee);

        // Act
        Optional<Employee> found = employeeRepository.findByEmail("john@example.com");

        // Assert
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getFullName());
    }

    @Test
    void findByEmail_WhenNotExists_ShouldReturnEmpty() {
        // Act
        Optional<Employee> found = employeeRepository.findByEmail("nonexistent@example.com");

        // Assert
        assertFalse(found.isPresent());
    }

    @Test
    void findByDepartmentId_ShouldReturnEmployeesInDepartment() {
        // Arrange
        employeeRepository.save(employee);

        // Act
        Page<Employee> result = employeeRepository.findByDepartmentId(
                department.getDepartmentId(),
                PageRequest.of(0, 10)
        );

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("John Doe", result.getContent().get(0).getFullName());
    }

    @Test
    void deleteEmployee_ShouldRemoveEmployee() {
        // Arrange
        Employee savedEmployee = employeeRepository.save(employee);
        Long id = savedEmployee.getEmployeeId();

        // Act
        employeeRepository.delete(savedEmployee);

        // Assert
        Optional<Employee> deleted = employeeRepository.findById(id);
        assertFalse(deleted.isPresent());
    }
}
