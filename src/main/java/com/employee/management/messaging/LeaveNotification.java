package com.employee.management.messaging;

import com.employee.management.entity.LeaveRequest.LeaveStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveNotification implements Serializable {
    
    private Long leaveRequestId;
    private String employeeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private LeaveStatus status;
    private String purpose;
}
