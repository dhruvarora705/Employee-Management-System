package com.employee.management.mapper;

import com.employee.management.dto.LeaveRequestDTO;
import com.employee.management.entity.LeaveRequest;
import org.springframework.stereotype.Component;

@Component
public class LeaveRequestMapper {

    public LeaveRequestDTO toDTO(LeaveRequest leaveRequest) {
        if (leaveRequest == null) {
            return null;
        }
        
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setLeaveId(leaveRequest.getLeaveId());
        dto.setEmployeeId(leaveRequest.getEmployee() != null ? leaveRequest.getEmployee().getEmployeeId() : null);
        dto.setEmployeeName(leaveRequest.getEmployee() != null ? leaveRequest.getEmployee().getFullName() : null);
        dto.setStartDate(leaveRequest.getStartDate());
        dto.setEndDate(leaveRequest.getEndDate());
        dto.setStatus(leaveRequest.getStatus());
        dto.setReason(leaveRequest.getReason());
        dto.setCreatedAt(leaveRequest.getCreatedAt());
        return dto;
    }

    public LeaveRequest toEntity(LeaveRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setLeaveId(dto.getLeaveId());
        leaveRequest.setStartDate(dto.getStartDate());
        leaveRequest.setEndDate(dto.getEndDate());
        leaveRequest.setStatus(dto.getStatus() != null ? dto.getStatus() : LeaveRequest.LeaveStatus.PENDING);
        leaveRequest.setReason(dto.getReason());
        return leaveRequest;
    }
}
