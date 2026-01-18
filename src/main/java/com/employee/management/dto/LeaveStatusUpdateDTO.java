package com.employee.management.dto;

import com.employee.management.entity.LeaveRequest.LeaveStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveStatusUpdateDTO {
    
    @NotNull(message = "Status is required")
    private LeaveStatus status;
}
