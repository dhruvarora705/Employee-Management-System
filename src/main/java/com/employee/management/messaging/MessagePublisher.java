package com.employee.management.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MessagePublisher {

    private static final Logger logger = LoggerFactory.getLogger(MessagePublisher.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.queue.employee.routing-key}")
    private String employeeRoutingKey;

    @Value("${rabbitmq.queue.leave.routing-key}")
    private String leaveRoutingKey;

    public MessagePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishEmployeeNotification(EmployeeNotification notification) {
        try {
            logger.info("Publishing employee notification: {}", notification);
            rabbitTemplate.convertAndSend(exchangeName, employeeRoutingKey, notification);
            logger.info("Successfully published employee notification for employee ID: {}", notification.getEmployeeId());
        } catch (AmqpException e) {
            logger.error("Failed to publish employee notification: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish employee notification", e);
        }
    }

    public void publishLeaveNotification(LeaveNotification notification) {
        try {
            logger.info("Publishing leave notification: {}", notification);
            rabbitTemplate.convertAndSend(exchangeName, leaveRoutingKey, notification);
            logger.info("Successfully published leave notification for leave request ID: {}", notification.getLeaveRequestId());
        } catch (AmqpException e) {
            logger.error("Failed to publish leave notification: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish leave notification", e);
        }
    }
}
