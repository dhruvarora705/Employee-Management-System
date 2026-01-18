package com.employee.management.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.queue.employee.name}")
    private String employeeQueueName;

    @Value("${rabbitmq.queue.employee.routing-key}")
    private String employeeRoutingKey;

    @Value("${rabbitmq.queue.leave.name}")
    private String leaveQueueName;

    @Value("${rabbitmq.queue.leave.routing-key}")
    private String leaveRoutingKey;

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(exchangeName);
    }

    @Bean
    public Queue employeeQueue() {
        return new Queue(employeeQueueName, true);
    }

    @Bean
    public Queue leaveQueue() {
        return new Queue(leaveQueueName, true);
    }

    @Bean
    public Binding employeeBinding(Queue employeeQueue, TopicExchange exchange) {
        return BindingBuilder.bind(employeeQueue).to(exchange).with(employeeRoutingKey);
    }

    @Bean
    public Binding leaveBinding(Queue leaveQueue, TopicExchange exchange) {
        return BindingBuilder.bind(leaveQueue).to(exchange).with(leaveRoutingKey);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}
