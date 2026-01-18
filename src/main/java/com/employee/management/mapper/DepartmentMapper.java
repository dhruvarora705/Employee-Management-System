package com.employee.management.mapper;

import com.employee.management.dto.DepartmentDTO;
import com.employee.management.entity.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {

    public DepartmentDTO toDTO(Department department) {
        if (department == null) {
            return null;
        }
        
        DepartmentDTO dto = new DepartmentDTO();
        dto.setDepartmentId(department.getDepartmentId());
        dto.setDepartmentName(department.getDepartmentName());
        dto.setLocation(department.getLocation());
        dto.setCreatedAt(department.getCreatedAt());
        dto.setUpdatedAt(department.getUpdatedAt());
        return dto;
    }

    public Department toEntity(DepartmentDTO dto) {
        if (dto == null) {
            return null;
        }
        
        Department department = new Department();
        department.setDepartmentId(dto.getDepartmentId());
        department.setDepartmentName(dto.getDepartmentName());
        department.setLocation(dto.getLocation());
        return department;
    }

    public void updateEntityFromDTO(DepartmentDTO dto, Department department) {
        if (dto.getDepartmentName() != null) {
            department.setDepartmentName(dto.getDepartmentName());
        }
        if (dto.getLocation() != null) {
            department.setLocation(dto.getLocation());
        }
    }
}
