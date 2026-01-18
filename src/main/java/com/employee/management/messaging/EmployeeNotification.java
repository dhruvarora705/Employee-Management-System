package com.employee.management.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeNotification implements Serializable {
    
    private Long employeeId;
    private String employeeName;
    private String department;
    private String email;
    private String purpose;
}
