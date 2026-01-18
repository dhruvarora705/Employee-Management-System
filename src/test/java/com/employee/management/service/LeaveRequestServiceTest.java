package com.employee.management.service;

import com.employee.management.dto.LeaveRequestDTO;
import com.employee.management.entity.Employee;
import com.employee.management.entity.LeaveRequest;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.mapper.LeaveRequestMapper;
import com.employee.management.messaging.MessagePublisher;
import com.employee.management.repository.EmployeeRepository;
import com.employee.management.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveRequestMapper leaveRequestMapper;

    @Mock
    private MessagePublisher messagePublisher;

    @InjectMocks
    private LeaveRequestService leaveRequestService;

    private LeaveRequest leaveRequest;
    private LeaveRequestDTO leaveRequestDTO;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setEmployeeId(1L);
        employee.setFullName("John Doe");

        leaveRequest = new LeaveRequest();
        leaveRequest.setLeaveId(1L);
        leaveRequest.setEmployee(employee);
        leaveRequest.setStartDate(LocalDate.now().plusDays(1));
        leaveRequest.setEndDate(LocalDate.now().plusDays(5));
        leaveRequest.setStatus(LeaveRequest.LeaveStatus.PENDING);
        leaveRequest.setReason("Vacation");

        leaveRequestDTO = new LeaveRequestDTO();
        leaveRequestDTO.setLeaveId(1L);
        leaveRequestDTO.setEmployeeId(1L);
        leaveRequestDTO.setStartDate(LocalDate.now().plusDays(1));
        leaveRequestDTO.setEndDate(LocalDate.now().plusDays(5));
        leaveRequestDTO.setStatus(LeaveRequest.LeaveStatus.PENDING);
        leaveRequestDTO.setReason("Vacation");
    }

    @Test
    void createLeaveRequest_WhenValid_ShouldCreateLeaveRequest() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(leaveRequestMapper.toEntity(leaveRequestDTO)).thenReturn(leaveRequest);
        when(leaveRequestRepository.save(leaveRequest)).thenReturn(leaveRequest);
        when(leaveRequestMapper.toDTO(leaveRequest)).thenReturn(leaveRequestDTO);

        // Act
        LeaveRequestDTO result = leaveRequestService.createLeaveRequest(leaveRequestDTO);

        // Assert
        assertNotNull(result);
        assertEquals(LeaveRequest.LeaveStatus.PENDING, result.getStatus());
        verify(leaveRequestRepository, times(1)).save(leaveRequest);
    }

    @Test
    void createLeaveRequest_WhenEndDateBeforeStartDate_ShouldThrowException() {
        // Arrange
        leaveRequestDTO.setStartDate(LocalDate.now().plusDays(5));
        leaveRequestDTO.setEndDate(LocalDate.now().plusDays(1));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            leaveRequestService.createLeaveRequest(leaveRequestDTO);
        });
    }

    @Test
    void updateLeaveStatus_WhenExists_ShouldUpdateStatus() {
        // Arrange
        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(leaveRequest));
        when(leaveRequestRepository.save(leaveRequest)).thenReturn(leaveRequest);
        when(leaveRequestMapper.toDTO(leaveRequest)).thenReturn(leaveRequestDTO);

        // Act
        LeaveRequestDTO result = leaveRequestService.updateLeaveStatus(1L, LeaveRequest.LeaveStatus.APPROVED);

        // Assert
        assertNotNull(result);
        verify(leaveRequestRepository, times(1)).save(leaveRequest);
        verify(messagePublisher, times(1)).publishLeaveNotification(any());
    }

    @Test
    void getEmployeeLeaveRequests_WhenEmployeeExists_ShouldReturnLeaveRequests() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(leaveRequestRepository.findByEmployeeId(1L)).thenReturn(List.of(leaveRequest));
        when(leaveRequestMapper.toDTO(any(LeaveRequest.class))).thenReturn(leaveRequestDTO);

        // Act
        List<LeaveRequestDTO> result = leaveRequestService.getEmployeeLeaveRequests(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(leaveRequestRepository, times(1)).findByEmployeeId(1L);
    }

    @Test
    void getEmployeeLeaveRequests_WhenEmployeeNotExists_ShouldThrowException() {
        // Arrange
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            leaveRequestService.getEmployeeLeaveRequests(1L);
        });
    }
}
