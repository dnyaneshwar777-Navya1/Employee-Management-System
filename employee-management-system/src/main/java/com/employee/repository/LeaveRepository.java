package com.employee.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.employee.entity.Leave;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    // Get all leaves of an employee
    List<Leave> findByEmployeeId(Long employeeId);

    // Get leaves by status
    List<Leave> findByStatus(String status);

    // Get leaves by leave type
    List<Leave> findByLeaveType(String leaveType);

    // Get leaves between two dates
    List<Leave> findByStartDateBetween(LocalDate startDate,
                                       LocalDate endDate);
    
    long countByStatus(String status);
    
    @Query("""
    	    SELECT COALESCE(SUM(l.totalDays), 0)
    	    FROM Leave l
    	    WHERE l.employee.id = :employeeId
    	    AND l.leaveType = :leaveType
    	    AND l.status = :status
    	""")
    	Long sumApprovedLeaveDays(
    	        @Param("employeeId") Long employeeId,
    	        @Param("leaveType") String leaveType,
    	        @Param("status") String status
    	);
}