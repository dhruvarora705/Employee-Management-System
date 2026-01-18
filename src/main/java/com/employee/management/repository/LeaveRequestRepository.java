package com.employee.management.repository;

import com.employee.management.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    
    @Query("SELECT l FROM LeaveRequest l WHERE l.employee.employeeId = :employeeId")
    List<LeaveRequest> findByEmployeeId(@Param("employeeId") Long employeeId);
}
