package com.employee.management.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentDTO {
    
    private Long departmentId;
    
    @NotBlank(message = "Department name is required")
    private String departmentName;
    
    private String location;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
