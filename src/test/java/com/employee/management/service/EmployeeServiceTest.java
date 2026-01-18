package com.employee.management.service;

import com.employee.management.dto.EmployeeDTO;
import com.employee.management.entity.Department;
import com.employee.management.entity.Employee;
import com.employee.management.exception.DuplicateResourceException;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.mapper.EmployeeMapper;
import com.employee.management.messaging.MessagePublisher;
import com.employee.management.repository.DepartmentRepository;
import com.employee.management.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private MessagePublisher messagePublisher;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;
    private EmployeeDTO employeeDTO;
    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setDepartmentId(1L);
        department.setDepartmentName("Engineering");

        employee = new Employee();
        employee.setEmployeeId(1L);
        employee.setFullName("John Doe");
        employee.setEmail("john@example.com");
        employee.setDepartment(department);
        employee.setSalary(new BigDecimal("50000"));
        employee.setJoiningDate(LocalDate.now());

        employeeDTO = new EmployeeDTO();
        employeeDTO.setEmployeeId(1L);
        employeeDTO.setFullName("John Doe");
        employeeDTO.setEmail("john@example.com");
        employeeDTO.setDepartmentId(1L);
        employeeDTO.setSalary(new BigDecimal("50000"));
        employeeDTO.setJoiningDate(LocalDate.now());
    }

    @Test
    void getAllEmployees_ShouldReturnPagedEmployees() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Employee> employeePage = new PageImpl<>(List.of(employee));
        when(employeeRepository.findAll(pageable)).thenReturn(employeePage);
        when(employeeMapper.toDTO(any(Employee.class))).thenReturn(employeeDTO);

        // Act
        Page<EmployeeDTO> result = employeeService.getAllEmployees(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(employeeRepository, times(1)).findAll(pageable);
    }

    @Test
    void getEmployeeById_WhenExists_ShouldReturnEmployee() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeMapper.toDTO(employee)).thenReturn(employeeDTO);

        // Act
        EmployeeDTO result = employeeService.getEmployeeById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getFullName());
        verify(employeeRepository, times(1)).findById(1L);
    }

    @Test
    void getEmployeeById_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            employeeService.getEmployeeById(1L);
        });
    }

    @Test
    void createEmployee_WhenValid_ShouldCreateEmployee() {
        // Arrange
        when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeMapper.toEntity(employeeDTO)).thenReturn(employee);
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toDTO(employee)).thenReturn(employeeDTO);

        // Act
        EmployeeDTO result = employeeService.createEmployee(employeeDTO);

        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getFullName());
        verify(employeeRepository, times(1)).save(employee);
        verify(messagePublisher, times(1)).publishEmployeeNotification(any());
    }

    @Test
    void createEmployee_WhenDuplicateEmail_ShouldThrowException() {
        // Arrange
        when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.of(employee));

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> {
            employeeService.createEmployee(employeeDTO);
        });
    }

    @Test
    void updateEmployee_WhenExists_ShouldUpdateEmployee() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toDTO(employee)).thenReturn(employeeDTO);

        // Act
        EmployeeDTO result = employeeService.updateEmployee(1L, employeeDTO);

        // Assert
        assertNotNull(result);
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void deleteEmployee_WhenExists_ShouldDeleteEmployee() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        // Act
        employeeService.deleteEmployee(1L);

        // Assert
        verify(employeeRepository, times(1)).delete(employee);
    }
}
