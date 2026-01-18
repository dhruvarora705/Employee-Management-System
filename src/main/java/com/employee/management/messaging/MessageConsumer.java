package com.employee.management.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class MessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(MessageConsumer.class);

    @RabbitListener(queues = "${rabbitmq.queue.employee.name}")
    public void consumeEmployeeNotification(EmployeeNotification notification) {
        try {
            logger.info("Received employee notification: {}", notification);
            
            // Simulate email sending
            simulateEmailSending(
                notification.getEmail(),
                "Welcome to the Company!",
                String.format("Dear %s, welcome to %s department!",
                    notification.getEmployeeName(),
                    notification.getDepartment())
            );
            
            logger.info("Successfully processed employee notification for: {}", notification.getEmployeeName());
        } catch (Exception e) {
            logger.error("Failed to process employee notification: {}", e.getMessage(), e);
            // In production, you might want to implement retry logic or dead letter queue
        }
    }

    @RabbitListener(queues = "${rabbitmq.queue.leave.name}")
    public void consumeLeaveNotification(LeaveNotification notification) {
        try {
            logger.info("Received leave notification: {}", notification);
            
            // Simulate email sending
            simulateEmailSending(
                "employee@example.com", // In production, fetch actual employee email
                "Leave Request Status Update",
                String.format("Dear %s, your leave request from %s to %s has been %s",
                    notification.getEmployeeName(),
                    notification.getStartDate(),
                    notification.getEndDate(),
                    notification.getStatus())
            );
            
            logger.info("Successfully processed leave notification for request ID: {}", notification.getLeaveRequestId());
        } catch (Exception e) {
            logger.error("Failed to process leave notification: {}", e.getMessage(), e);
            // In production, you might want to implement retry logic or dead letter queue
        }
    }

    private void simulateEmailSending(String to, String subject, String body) {
        logger.info("=== Simulating Email Sending ===");
        logger.info("To: {}", to);
        logger.info("Subject: {}", subject);
        logger.info("Body: {}", body);
        logger.info("=== Email Sent Successfully ===");
    }
}
