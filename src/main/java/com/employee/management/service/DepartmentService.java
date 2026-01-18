package com.employee.management.service;

import com.employee.management.dto.DepartmentDTO;
import com.employee.management.dto.EmployeeDTO;
import com.employee.management.entity.Department;
import com.employee.management.exception.DuplicateResourceException;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.mapper.DepartmentMapper;
import com.employee.management.mapper.EmployeeMapper;
import com.employee.management.repository.DepartmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DepartmentService {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;

    public DepartmentService(DepartmentRepository departmentRepository,
                           DepartmentMapper departmentMapper,
                           EmployeeMapper employeeMapper) {
        this.departmentRepository = departmentRepository;
        this.departmentMapper = departmentMapper;
        this.employeeMapper = employeeMapper;
    }

    public List<DepartmentDTO> getAllDepartments() {
        logger.info("Fetching all departments");
        return departmentRepository.findAll().stream()
                .map(departmentMapper::toDTO)
                .collect(Collectors.toList());
    }

    public DepartmentDTO getDepartmentById(Long id) {
        logger.info("Fetching department with ID: {}", id);
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        return departmentMapper.toDTO(department);
    }

    public DepartmentDTO createDepartment(DepartmentDTO departmentDTO) {
        logger.info("Creating new department: {}", departmentDTO.getDepartmentName());
        
        // Check for duplicate department name
        departmentRepository.findByDepartmentName(departmentDTO.getDepartmentName())
                .ifPresent(d -> {
                    throw new DuplicateResourceException("Department with name '" + 
                            departmentDTO.getDepartmentName() + "' already exists");
                });

        Department department = departmentMapper.toEntity(departmentDTO);
        Department savedDepartment = departmentRepository.save(department);
        logger.info("Department created successfully with ID: {}", savedDepartment.getDepartmentId());
        
        return departmentMapper.toDTO(savedDepartment);
    }

    public DepartmentDTO updateDepartment(Long id, DepartmentDTO departmentDTO) {
        logger.info("Updating department with ID: {}", id);
        
        Department existingDepartment = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));

        // Check for duplicate department name if name is being changed
        if (!existingDepartment.getDepartmentName().equals(departmentDTO.getDepartmentName())) {
            departmentRepository.findByDepartmentName(departmentDTO.getDepartmentName())
                    .ifPresent(d -> {
                        throw new DuplicateResourceException("Department with name '" + 
                                departmentDTO.getDepartmentName() + "' already exists");
                    });
        }

        departmentMapper.updateEntityFromDTO(departmentDTO, existingDepartment);
        Department updatedDepartment = departmentRepository.save(existingDepartment);
        logger.info("Department updated successfully: {}", id);
        
        return departmentMapper.toDTO(updatedDepartment);
    }

    public void deleteDepartment(Long id) {
        logger.info("Deleting department with ID: {}", id);
        
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));

        if (!department.getEmployees().isEmpty()) {
            throw new IllegalStateException("Cannot delete department with existing employees");
        }

        departmentRepository.delete(department);
        logger.info("Department deleted successfully: {}", id);
    }

    public List<EmployeeDTO> getDepartmentEmployees(Long departmentId) {
        logger.info("Fetching employees for department ID: {}", departmentId);
        
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId));

        return department.getEmployees().stream()
                .map(employeeMapper::toDTO)
                .collect(Collectors.toList());
    }
}
