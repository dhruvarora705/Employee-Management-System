package com.employee.management.service;

import com.employee.management.dto.LeaveRequestDTO;
import com.employee.management.entity.Employee;
import com.employee.management.entity.LeaveRequest;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.mapper.LeaveRequestMapper;
import com.employee.management.messaging.LeaveNotification;
import com.employee.management.messaging.MessagePublisher;
import com.employee.management.repository.EmployeeRepository;
import com.employee.management.repository.LeaveRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeaveRequestService {

    private static final Logger logger = LoggerFactory.getLogger(LeaveRequestService.class);

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRequestMapper leaveRequestMapper;
    private final MessagePublisher messagePublisher;

    public LeaveRequestService(LeaveRequestRepository leaveRequestRepository,
                              EmployeeRepository employeeRepository,
                              LeaveRequestMapper leaveRequestMapper,
                              MessagePublisher messagePublisher) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.employeeRepository = employeeRepository;
        this.leaveRequestMapper = leaveRequestMapper;
        this.messagePublisher = messagePublisher;
    }

    public LeaveRequestDTO createLeaveRequest(LeaveRequestDTO leaveRequestDTO) {
        logger.info("Creating new leave request for employee ID: {}", leaveRequestDTO.getEmployeeId());

        // Validate dates
        if (leaveRequestDTO.getEndDate().isBefore(leaveRequestDTO.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        // Verify employee exists
        Employee employee = employeeRepository.findById(leaveRequestDTO.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", leaveRequestDTO.getEmployeeId()));

        LeaveRequest leaveRequest = leaveRequestMapper.toEntity(leaveRequestDTO);
        leaveRequest.setEmployee(employee);
        leaveRequest.setStatus(LeaveRequest.LeaveStatus.PENDING);

        LeaveRequest savedLeaveRequest = leaveRequestRepository.save(leaveRequest);
        logger.info("Leave request created successfully with ID: {}", savedLeaveRequest.getLeaveId());

        return leaveRequestMapper.toDTO(savedLeaveRequest);
    }

    public LeaveRequestDTO updateLeaveStatus(Long leaveId, LeaveRequest.LeaveStatus newStatus) {
        logger.info("Updating leave request status. Leave ID: {}, New Status: {}", leaveId, newStatus);

        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave Request", "id", leaveId));

        LeaveRequest.LeaveStatus oldStatus = leaveRequest.getStatus();
        leaveRequest.setStatus(newStatus);
        LeaveRequest updatedLeaveRequest = leaveRequestRepository.save(leaveRequest);
        logger.info("Leave request status updated from {} to {}", oldStatus, newStatus);

        // Publish leave notification only if status actually changed
        if (oldStatus != newStatus) {
            try {
                LeaveNotification notification = new LeaveNotification(
                        updatedLeaveRequest.getLeaveId(),
                        updatedLeaveRequest.getEmployee().getFullName(),
                        updatedLeaveRequest.getStartDate(),
                        updatedLeaveRequest.getEndDate(),
                        newStatus,
                        "Status update notification"
                );
                messagePublisher.publishLeaveNotification(notification);
            } catch (Exception e) {
                logger.error("Failed to publish leave notification: {}", e.getMessage());
                // Continue execution - notification failure shouldn't fail status update
            }
        }

        return leaveRequestMapper.toDTO(updatedLeaveRequest);
    }

    public List<LeaveRequestDTO> getEmployeeLeaveRequests(Long employeeId) {
        logger.info("Fetching leave requests for employee ID: {}", employeeId);

        // Verify employee exists
        employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", employeeId));

        return leaveRequestRepository.findByEmployeeId(employeeId).stream()
                .map(leaveRequestMapper::toDTO)
                .collect(Collectors.toList());
    }

    public LeaveRequestDTO getLeaveRequestById(Long leaveId) {
        logger.info("Fetching leave request with ID: {}", leaveId);
        LeaveRequest leaveRequest = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave Request", "id", leaveId));
        return leaveRequestMapper.toDTO(leaveRequest);
    }

    public List<LeaveRequestDTO> getAllLeaveRequests() {
        logger.info("Fetching all leave requests");
        return leaveRequestRepository.findAll().stream()
                .map(leaveRequestMapper::toDTO)
                .collect(Collectors.toList());
    }
}
