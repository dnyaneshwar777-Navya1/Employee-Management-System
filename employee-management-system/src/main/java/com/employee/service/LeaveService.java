package com.employee.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.employee.dto.LeaveBalanceDTO;
import com.employee.dto.LeaveDTO;
import com.employee.dto.LeaveSummaryDTO;
import com.employee.entity.Employee;
import com.employee.entity.Leave;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.LeaveRepository;

import jakarta.mail.MessagingException;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public LeaveService(
            LeaveRepository leaveRepository,
            EmployeeRepository employeeRepository,
            ModelMapper modelMapper,
            EmailService emailService,
            NotificationService notificationService) {

        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
        this.emailService = emailService;
        this.notificationService = notificationService;
    }
    
    public LeaveDTO applyLeave(LeaveDTO dto) {

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + dto.getEmployeeId()));

        Leave leave = new Leave();

        leave.setEmployee(employee);
        leave.setLeaveType(dto.getLeaveType());
        leave.setStartDate(dto.getStartDate());
        leave.setEndDate(dto.getEndDate());
        leave.setReason(dto.getReason());

        // Calculate total leave days
        int totalDays = (int) ChronoUnit.DAYS.between(
                dto.getStartDate(),
                dto.getEndDate()) + 1;

        leave.setTotalDays(totalDays);

        // Default values
        leave.setStatus("PENDING");
        leave.setAppliedDate(LocalDate.now());

        Leave savedLeave = leaveRepository.save(leave);
        
     // =====================================================
     // CREATE LEAVE APPLICATION NOTIFICATION
     // =====================================================

     try {

         notificationService.createNotification(
                 employee.getId(),
                 "Leave Application Submitted",
                 "Your "
                         + savedLeave.getLeaveType()
                         + " leave request from "
                         + savedLeave.getStartDate()
                         + " to "
                         + savedLeave.getEndDate()
                         + " has been submitted successfully.",
                 "INFO"
         );

     } catch (Exception e) {

         e.printStackTrace();
     }

     // Send Leave Application Email
     try {

         String employeeName =
                 employee.getFirstName()
                 + " "
                 + employee.getLastName();

         emailService.sendLeaveAppliedEmail(
                 employee.getEmail(),
                 employeeName,
                 savedLeave.getLeaveType(),
                 savedLeave.getStartDate(),
                 savedLeave.getEndDate(),
                 savedLeave.getTotalDays(),
                 savedLeave.getReason()
         );

     } catch (MessagingException e) {

         throw new RuntimeException(
                 "Leave applied, but email notification could not be sent.",
                 e
         );
     }

     LeaveDTO response = new LeaveDTO();

        response.setId(savedLeave.getId());
        response.setEmployeeId(employee.getId());
        response.setLeaveType(savedLeave.getLeaveType());
        response.setStartDate(savedLeave.getStartDate());
        response.setEndDate(savedLeave.getEndDate());
        response.setTotalDays(savedLeave.getTotalDays());
        response.setReason(savedLeave.getReason());
        response.setStatus(savedLeave.getStatus());
        response.setAppliedDate(savedLeave.getAppliedDate());

        return response;
    }
    
 // Get all leave requests
    public List<Leave> getAllLeaves() {
        return leaveRepository.findAll();
    }

    // Get leaves by employee
    public List<Leave> getLeavesByEmployee(Long employeeId) {
        return leaveRepository.findByEmployeeId(employeeId);
    }

    // Get leaves by status
    public List<Leave> getLeavesByStatus(String status) {
        return leaveRepository.findByStatus(status);
    }

    // Get leaves by leave type
    public List<Leave> getLeavesByType(String leaveType) {
        return leaveRepository.findByLeaveType(leaveType);
    }
    
 // Approve Leave
    public LeaveDTO approveLeave(Long leaveId) {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() ->
                        new RuntimeException("Leave not found with id : " + leaveId));

        leave.setStatus("APPROVED");

        Leave updatedLeave = leaveRepository.save(leave);
        
     // =====================================================
     // CREATE LEAVE APPROVED NOTIFICATION
     // =====================================================

     try {

         notificationService.createNotification(
                 updatedLeave.getEmployee().getId(),
                 "Leave Approved",
                 "Your "
                         + updatedLeave.getLeaveType()
                         + " leave from "
                         + updatedLeave.getStartDate()
                         + " to "
                         + updatedLeave.getEndDate()
                         + " has been approved.",
                 "SUCCESS"
         );

     } catch (Exception e) {

         e.printStackTrace();
     }

        try {

            emailService.sendLeaveStatusEmail(
                    updatedLeave.getEmployee().getEmail(),
                    updatedLeave.getEmployee().getFirstName(),
                    updatedLeave.getStatus());

        } catch (MessagingException e) {

            e.printStackTrace();

        }

        LeaveDTO dto = new LeaveDTO();
        dto.setId(updatedLeave.getId());
        dto.setEmployeeId(updatedLeave.getEmployee().getId());
        dto.setLeaveType(updatedLeave.getLeaveType());
        dto.setStartDate(updatedLeave.getStartDate());
        dto.setEndDate(updatedLeave.getEndDate());
        dto.setTotalDays(updatedLeave.getTotalDays());
        dto.setReason(updatedLeave.getReason());
        dto.setStatus(updatedLeave.getStatus());
        dto.setAppliedDate(updatedLeave.getAppliedDate());

        return dto;
    }
    
 // Reject Leave
    public LeaveDTO rejectLeave(Long leaveId) {

        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() ->
                        new RuntimeException("Leave not found with id : " + leaveId));

        leave.setStatus("REJECTED");

        Leave updatedLeave = leaveRepository.save(leave);
        
     // =====================================================
     // CREATE LEAVE REJECTED NOTIFICATION
     // =====================================================

     try {

         notificationService.createNotification(
                 updatedLeave.getEmployee().getId(),
                 "Leave Rejected",
                 "Your "
                         + updatedLeave.getLeaveType()
                         + " leave request from "
                         + updatedLeave.getStartDate()
                         + " to "
                         + updatedLeave.getEndDate()
                         + " has been rejected.",
                 "ERROR"
         );

     } catch (Exception e) {

         e.printStackTrace();
     }

        try {

            emailService.sendLeaveStatusEmail(
                    updatedLeave.getEmployee().getEmail(),
                    updatedLeave.getEmployee().getFirstName(),
                    updatedLeave.getStatus());

        } catch (MessagingException e) {

            e.printStackTrace();

        }

        LeaveDTO dto = new LeaveDTO();
        dto.setId(updatedLeave.getId());
        dto.setEmployeeId(updatedLeave.getEmployee().getId());
        dto.setLeaveType(updatedLeave.getLeaveType());
        dto.setStartDate(updatedLeave.getStartDate());
        dto.setEndDate(updatedLeave.getEndDate());
        dto.setTotalDays(updatedLeave.getTotalDays());
        dto.setReason(updatedLeave.getReason());
        dto.setStatus(updatedLeave.getStatus());
        dto.setAppliedDate(updatedLeave.getAppliedDate());

        return dto;
    }
    
    public LeaveSummaryDTO getLeaveSummary() {

        LeaveSummaryDTO summary = new LeaveSummaryDTO();

        summary.setTotalLeaves(leaveRepository.count());

        summary.setApprovedLeaves(
                leaveRepository.countByStatus("APPROVED"));

        summary.setRejectedLeaves(
                leaveRepository.countByStatus("REJECTED"));

        summary.setPendingLeaves(
                leaveRepository.countByStatus("PENDING"));

        return summary;
    }
    
    public LeaveDTO updateLeaveStatus(Long id, String status) {

        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Leave request not found"));

        leave.setStatus(status);

        Leave updatedLeave = leaveRepository.save(leave);

        try {

            emailService.sendLeaveStatusEmail(
                    updatedLeave.getEmployee().getEmail(),
                    updatedLeave.getEmployee().getFirstName(),
                    updatedLeave.getStatus());

        } catch (Exception e) {

            e.printStackTrace();

        }

        return modelMapper.map(updatedLeave, LeaveDTO.class);
    }
    
    
    public LeaveBalanceDTO getLeaveBalance(Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + employeeId
                        )
                );

        final int CASUAL_TOTAL = 12;
        final int SICK_TOTAL = 10;
        final int EARNED_TOTAL = 15;

        int casualUsed = getApprovedDays(
                employeeId,
                "CASUAL"
        );

        int sickUsed = getApprovedDays(
                employeeId,
                "SICK"
        );

        int earnedUsed = getApprovedDays(
                employeeId,
                "EARNED"
        );

        LeaveBalanceDTO dto = new LeaveBalanceDTO();

        dto.setEmployeeId(employee.getId());

        dto.setEmployeeName(
                employee.getFirstName() + " " +
                employee.getLastName()
        );

        // Casual Leave
        dto.setCasualTotal(CASUAL_TOTAL);
        dto.setCasualUsed(casualUsed);
        dto.setCasualRemaining(
                Math.max(CASUAL_TOTAL - casualUsed, 0)
        );

        // Sick Leave
        dto.setSickTotal(SICK_TOTAL);
        dto.setSickUsed(sickUsed);
        dto.setSickRemaining(
                Math.max(SICK_TOTAL - sickUsed, 0)
        );

        // Earned Leave
        dto.setEarnedTotal(EARNED_TOTAL);
        dto.setEarnedUsed(earnedUsed);
        dto.setEarnedRemaining(
                Math.max(EARNED_TOTAL - earnedUsed, 0)
        );

        // Unpaid Leave
        dto.setUnpaidBalance("Unlimited");

        return dto;
    }
    
    private int getApprovedDays(
            Long employeeId,
            String leaveType
    ) {

        Long days = leaveRepository.sumApprovedLeaveDays(
                employeeId,
                leaveType,
                "APPROVED"
        );

        return days == null
                ? 0
                : days.intValue();
    }
    
    

}