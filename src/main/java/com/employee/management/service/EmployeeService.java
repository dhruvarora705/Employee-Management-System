package com.employee.management.service;

import com.employee.management.dto.EmployeeDTO;
import com.employee.management.entity.Department;
import com.employee.management.entity.Employee;
import com.employee.management.exception.DuplicateResourceException;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.mapper.EmployeeMapper;
import com.employee.management.messaging.EmployeeNotification;
import com.employee.management.messaging.MessagePublisher;
import com.employee.management.repository.DepartmentRepository;
import com.employee.management.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final MessagePublisher messagePublisher;

    public EmployeeService(EmployeeRepository employeeRepository,
                          DepartmentRepository departmentRepository,
                          EmployeeMapper employeeMapper,
                          MessagePublisher messagePublisher) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.employeeMapper = employeeMapper;
        this.messagePublisher = messagePublisher;
    }

    public Page<EmployeeDTO> getAllEmployees(Pageable pageable) {
        logger.info("Fetching employees with pagination: {}", pageable);
        return employeeRepository.findAll(pageable)
                .map(employeeMapper::toDTO);
    }

    public Page<EmployeeDTO> getEmployeesByDepartment(Long departmentId, Pageable pageable) {
        logger.info("Fetching employees for department ID: {} with pagination", departmentId);
        
        // Verify department exists
        departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", departmentId));

        return employeeRepository.findByDepartmentId(departmentId, pageable)
                .map(employeeMapper::toDTO);
    }

    public EmployeeDTO getEmployeeById(Long id) {
        logger.info("Fetching employee with ID: {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        return employeeMapper.toDTO(employee);
    }

    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
        logger.info("Creating new employee: {}", employeeDTO.getEmail());

        // Check for duplicate email
        employeeRepository.findByEmail(employeeDTO.getEmail())
                .ifPresent(e -> {
                    throw new DuplicateResourceException("Employee with email '" + 
                            employeeDTO.getEmail() + "' already exists");
                });

        // Verify department exists
        Department department = departmentRepository.findById(employeeDTO.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", employeeDTO.getDepartmentId()));

        Employee employee = employeeMapper.toEntity(employeeDTO);
        employee.setDepartment(department);
        Employee savedEmployee = employeeRepository.save(employee);
        logger.info("Employee created successfully with ID: {}", savedEmployee.getEmployeeId());

        // Publish employee notification
        try {
            EmployeeNotification notification = new EmployeeNotification(
                    savedEmployee.getEmployeeId(),
                    savedEmployee.getFullName(),
                    department.getDepartmentName(),
                    savedEmployee.getEmail(),
                    "Welcome notification"
            );
            messagePublisher.publishEmployeeNotification(notification);
        } catch (Exception e) {
            logger.error("Failed to publish employee notification: {}", e.getMessage());
            // Continue execution - notification failure shouldn't fail employee creation
        }

        return employeeMapper.toDTO(savedEmployee);
    }

    public EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO) {
        logger.info("Updating employee with ID: {}", id);

        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));

        // Check for duplicate email if email is being changed
        if (!existingEmployee.getEmail().equals(employeeDTO.getEmail())) {
            employeeRepository.findByEmail(employeeDTO.getEmail())
                    .ifPresent(e -> {
                        throw new DuplicateResourceException("Employee with email '" + 
                                employeeDTO.getEmail() + "' already exists");
                    });
        }

        // Update department if changed
        if (employeeDTO.getDepartmentId() != null && 
                !existingEmployee.getDepartment().getDepartmentId().equals(employeeDTO.getDepartmentId())) {
            Department newDepartment = departmentRepository.findById(employeeDTO.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department", "id", employeeDTO.getDepartmentId()));
            existingEmployee.setDepartment(newDepartment);
        }

        employeeMapper.updateEntityFromDTO(employeeDTO, existingEmployee);
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        logger.info("Employee updated successfully: {}", id);

        return employeeMapper.toDTO(updatedEmployee);
    }

    public void deleteEmployee(Long id) {
        logger.info("Deleting employee with ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));

        employeeRepository.delete(employee);
        logger.info("Employee deleted successfully: {}", id);
    }
}
