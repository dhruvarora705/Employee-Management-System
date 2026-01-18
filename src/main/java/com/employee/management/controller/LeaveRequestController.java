package com.employee.management.controller;

import com.employee.management.dto.ApiResponse;
import com.employee.management.dto.LeaveRequestDTO;
import com.employee.management.dto.LeaveStatusUpdateDTO;
import com.employee.management.service.LeaveRequestService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveRequestController {

    private static final Logger logger = LoggerFactory.getLogger(LeaveRequestController.class);

    private final LeaveRequestService leaveRequestService;

    public LeaveRequestController(LeaveRequestService leaveRequestService) {
        this.leaveRequestService = leaveRequestService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<LeaveRequestDTO>> createLeaveRequest(
            @Valid @RequestBody LeaveRequestDTO leaveRequestDTO) {
        logger.info("POST /api/leaves - Creating new leave request");
        LeaveRequestDTO createdLeaveRequest = leaveRequestService.createLeaveRequest(leaveRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Leave request submitted successfully", createdLeaveRequest));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LeaveRequestDTO>> updateLeaveStatus(
            @PathVariable Long id,
            @Valid @RequestBody LeaveStatusUpdateDTO statusUpdateDTO) {
        logger.info("PUT /api/leaves/{}/status - Updating leave request status", id);
        LeaveRequestDTO updatedLeaveRequest = leaveRequestService.updateLeaveStatus(id, statusUpdateDTO.getStatus());
        return ResponseEntity.ok(ApiResponse.success("Leave request status updated successfully", updatedLeaveRequest));
    }

    @GetMapping("/employee/{empId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<List<LeaveRequestDTO>>> getEmployeeLeaveRequests(@PathVariable Long empId) {
        logger.info("GET /api/leaves/employee/{} - Fetching leave requests for employee", empId);
        List<LeaveRequestDTO> leaveRequests = leaveRequestService.getEmployeeLeaveRequests(empId);
        return ResponseEntity.ok(ApiResponse.success("Leave requests retrieved successfully", leaveRequests));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<LeaveRequestDTO>> getLeaveRequestById(@PathVariable Long id) {
        logger.info("GET /api/leaves/{} - Fetching leave request by ID", id);
        LeaveRequestDTO leaveRequest = leaveRequestService.getLeaveRequestById(id);
        return ResponseEntity.ok(ApiResponse.success("Leave request retrieved successfully", leaveRequest));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<LeaveRequestDTO>>> getAllLeaveRequests() {
        logger.info("GET /api/leaves - Fetching all leave requests");
        List<LeaveRequestDTO> leaveRequests = leaveRequestService.getAllLeaveRequests();
        return ResponseEntity.ok(ApiResponse.success("All leave requests retrieved successfully", leaveRequests));
    }
}
