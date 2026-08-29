package com.employee.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.employee.dto.LeaveBalanceDTO;
import com.employee.dto.LeaveDTO;
import com.employee.dto.LeaveSummaryDTO;
import com.employee.entity.Leave;
import com.employee.service.LeaveService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/leaves")
@Tag(name = "Employee Controller", description = "Employee Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    // Apply Leave
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveDTO applyLeave(@Valid @RequestBody LeaveDTO leaveDTO) {

        return leaveService.applyLeave(leaveDTO);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Leave> getAllLeaves() {
        return leaveService.getAllLeaves();
    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/employee/{employeeId}")
    public List<Leave> getLeavesByEmployee(
            @PathVariable Long employeeId) {

        return leaveService.getLeavesByEmployee(employeeId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/status/{status}")
    public List<Leave> getLeavesByStatus(
            @PathVariable String status) {

        return leaveService.getLeavesByStatus(status.toUpperCase());
    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/type/{leaveType}")
    public List<Leave> getLeavesByType(
            @PathVariable String leaveType) {

        return leaveService.getLeavesByType(leaveType.toUpperCase());
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{leaveId}/approve")
    public LeaveDTO approveLeave(@PathVariable Long leaveId) {

        return leaveService.approveLeave(leaveId);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{leaveId}/reject")
    public LeaveDTO rejectLeave(@PathVariable Long leaveId) {

        return leaveService.rejectLeave(leaveId);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/summary")
    public LeaveSummaryDTO getLeaveSummary() {

        return leaveService.getLeaveSummary();
    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/balance/{employeeId}")
    public LeaveBalanceDTO getLeaveBalance(
            @PathVariable Long employeeId) {

        return leaveService.getLeaveBalance(employeeId);
    }
}