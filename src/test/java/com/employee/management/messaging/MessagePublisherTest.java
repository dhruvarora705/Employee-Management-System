package com.employee.management.messaging;

import com.employee.management.entity.LeaveRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MessagePublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private MessagePublisher messagePublisher;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(messagePublisher, "exchangeName", "employee.exchange");
        ReflectionTestUtils.setField(messagePublisher, "employeeRoutingKey", "employee.notification");
        ReflectionTestUtils.setField(messagePublisher, "leaveRoutingKey", "leave.notification");
    }

    @Test
    void publishEmployeeNotification_ShouldSendMessage() {
        // Arrange
        EmployeeNotification notification = new EmployeeNotification(
                1L,
                "John Doe",
                "Engineering",
                "john@example.com",
                "Welcome notification"
        );

        // Act
        messagePublisher.publishEmployeeNotification(notification);

        // Assert
        ArgumentCaptor<EmployeeNotification> captor = ArgumentCaptor.forClass(EmployeeNotification.class);
        verify(rabbitTemplate, times(1)).convertAndSend(
                eq("employee.exchange"),
                eq("employee.notification"),
                captor.capture()
        );
        
        EmployeeNotification sentNotification = captor.getValue();
        assertEquals("John Doe", sentNotification.getEmployeeName());
        assertEquals("john@example.com", sentNotification.getEmail());
    }

    @Test
    void publishLeaveNotification_ShouldSendMessage() {
        // Arrange
        LeaveNotification notification = new LeaveNotification(
                1L,
                "John Doe",
                LocalDate.now(),
                LocalDate.now().plusDays(5),
                LeaveRequest.LeaveStatus.APPROVED,
                "Status update"
        );

        // Act
        messagePublisher.publishLeaveNotification(notification);

        // Assert
        ArgumentCaptor<LeaveNotification> captor = ArgumentCaptor.forClass(LeaveNotification.class);
        verify(rabbitTemplate, times(1)).convertAndSend(
                eq("employee.exchange"),
                eq("leave.notification"),
                captor.capture()
        );
        
        LeaveNotification sentNotification = captor.getValue();
        assertEquals("John Doe", sentNotification.getEmployeeName());
        assertEquals(LeaveRequest.LeaveStatus.APPROVED, sentNotification.getStatus());
    }
}
