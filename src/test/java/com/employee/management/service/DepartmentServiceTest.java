package com.employee.management.service;

import com.employee.management.dto.DepartmentDTO;
import com.employee.management.entity.Department;
import com.employee.management.exception.DuplicateResourceException;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.mapper.DepartmentMapper;
import com.employee.management.mapper.EmployeeMapper;
import com.employee.management.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private DepartmentMapper departmentMapper;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private DepartmentService departmentService;

    private Department department;
    private DepartmentDTO departmentDTO;

    @BeforeEach
    void setUp() {
        department = new Department();
        department.setDepartmentId(1L);
        department.setDepartmentName("Engineering");
        department.setLocation("Building A");
        department.setEmployees(new ArrayList<>());

        departmentDTO = new DepartmentDTO();
        departmentDTO.setDepartmentId(1L);
        departmentDTO.setDepartmentName("Engineering");
        departmentDTO.setLocation("Building A");
    }

    @Test
    void getAllDepartments_ShouldReturnAllDepartments() {
        // Arrange
        List<Department> departments = List.of(department);
        when(departmentRepository.findAll()).thenReturn(departments);
        when(departmentMapper.toDTO(any(Department.class))).thenReturn(departmentDTO);

        // Act
        List<DepartmentDTO> result = departmentService.getAllDepartments();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(departmentRepository, times(1)).findAll();
    }

    @Test
    void getDepartmentById_WhenExists_ShouldReturnDepartment() {
        // Arrange
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentMapper.toDTO(department)).thenReturn(departmentDTO);

        // Act
        DepartmentDTO result = departmentService.getDepartmentById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Engineering", result.getDepartmentName());
        verify(departmentRepository, times(1)).findById(1L);
    }

    @Test
    void getDepartmentById_WhenNotExists_ShouldThrowException() {
        // Arrange
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            departmentService.getDepartmentById(1L);
        });
    }

    @Test
    void createDepartment_WhenValid_ShouldCreateDepartment() {
        // Arrange
        when(departmentRepository.findByDepartmentName("Engineering")).thenReturn(Optional.empty());
        when(departmentMapper.toEntity(departmentDTO)).thenReturn(department);
        when(departmentRepository.save(department)).thenReturn(department);
        when(departmentMapper.toDTO(department)).thenReturn(departmentDTO);

        // Act
        DepartmentDTO result = departmentService.createDepartment(departmentDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Engineering", result.getDepartmentName());
        verify(departmentRepository, times(1)).save(department);
    }

    @Test
    void createDepartment_WhenDuplicateName_ShouldThrowException() {
        // Arrange
        when(departmentRepository.findByDepartmentName("Engineering")).thenReturn(Optional.of(department));

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> {
            departmentService.createDepartment(departmentDTO);
        });
    }

    @Test
    void updateDepartment_WhenExists_ShouldUpdateDepartment() {
        // Arrange
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(departmentRepository.save(department)).thenReturn(department);
        when(departmentMapper.toDTO(department)).thenReturn(departmentDTO);

        // Act
        DepartmentDTO result = departmentService.updateDepartment(1L, departmentDTO);

        // Assert
        assertNotNull(result);
        verify(departmentRepository, times(1)).save(department);
    }

    @Test
    void deleteDepartment_WhenNoEmployees_ShouldDeleteDepartment() {
        // Arrange
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        // Act
        departmentService.deleteDepartment(1L);

        // Assert
        verify(departmentRepository, times(1)).delete(department);
    }

    @Test
    void deleteDepartment_WhenHasEmployees_ShouldThrowException() {
        // Arrange
        department.getEmployees().add(new com.employee.management.entity.Employee());
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            departmentService.deleteDepartment(1L);
        });
    }
}
