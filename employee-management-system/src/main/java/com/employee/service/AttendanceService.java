package com.employee.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.employee.dto.AttendanceDTO;
import com.employee.dto.AttendanceDashboardDTO;
import com.employee.dto.AttendanceSummaryDTO;
import com.employee.entity.Attendance;
import com.employee.entity.Employee;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.repository.AttendanceRepository;
import com.employee.repository.EmployeeRepository;

import jakarta.mail.MessagingException;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository,
            ModelMapper modelMapper,
            EmailService emailService,
            NotificationService notificationService) {

        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
        this.emailService = emailService;
        this.notificationService = notificationService;
    }
    
    

 // Mark Attendance
    public AttendanceDTO markAttendance(AttendanceDTO dto) {

        // Check if attendance already exists
        if (attendanceRepository.existsByEmployeeIdAndAttendanceDate(
                dto.getEmployeeId(),
                dto.getAttendanceDate())) {

            throw new RuntimeException(
                    "Attendance already marked for this date.");
        }

        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + dto.getEmployeeId()));

        Attendance attendance = new Attendance();

        attendance.setAttendanceDate(dto.getAttendanceDate());
        attendance.setStatus(dto.getStatus());
        attendance.setEmployee(employee);
        
        attendance.setLate(
        	    dto.getLate() != null && dto.getLate()
        	);

        	attendance.setHalfDay(
        	    dto.getHalfDay() != null && dto.getHalfDay()
        	);

        Attendance saved = attendanceRepository.save(attendance);
     // =====================================================
     // CREATE ATTENDANCE NOTIFICATION
     // =====================================================

     try {

         String notificationTitle;
         String notificationMessage;
         String notificationType;

         if ("PRESENT".equalsIgnoreCase(saved.getStatus())) {

             notificationTitle = "Attendance Marked";
             notificationMessage =
                     "Your attendance for "
                     + saved.getAttendanceDate()
                     + " has been marked as PRESENT.";
             notificationType = "SUCCESS";

         } else if ("LATE".equalsIgnoreCase(saved.getStatus())) {

             notificationTitle = "Late Attendance";
             notificationMessage =
                     "Your attendance for "
                     + saved.getAttendanceDate()
                     + " has been marked as LATE.";
             notificationType = "WARNING";

         } else if ("HALF_DAY".equalsIgnoreCase(saved.getStatus())) {

             notificationTitle = "Half-Day Attendance";
             notificationMessage =
                     "Your attendance for "
                     + saved.getAttendanceDate()
                     + " has been marked as HALF DAY.";
             notificationType = "WARNING";

         } else if ("ABSENT".equalsIgnoreCase(saved.getStatus())) {

             notificationTitle = "Absent";
             notificationMessage =
                     "Your attendance for "
                     + saved.getAttendanceDate()
                     + " has been marked as ABSENT.";
             notificationType = "ERROR";

         } else {

             notificationTitle = "Attendance Updated";
             notificationMessage =
                     "Your attendance for "
                     + saved.getAttendanceDate()
                     + " has been updated to "
                     + saved.getStatus() + ".";
             notificationType = "INFO";
         }

         notificationService.createNotification(
                 employee.getId(),
                 notificationTitle,
                 notificationMessage,
                 notificationType
         );

     } catch (Exception e) {

         e.printStackTrace();
     }
        
        try {
            emailService.sendAttendanceEmail(
                    employee.getEmail(),
                    employee.getFirstName(),
                    saved.getAttendanceDate(),
                    saved.getStatus(),
                    saved.getCheckInTime(),
                    saved.getCheckOutTime(),
                    saved.getWorkingHours()
            );
        } catch (MessagingException e) {
            throw new RuntimeException(
                    "Attendance marked, but email notification could not be sent.",
                    e);
        }

        AttendanceDTO response = new AttendanceDTO();

        response.setId(saved.getId());
        response.setAttendanceDate(saved.getAttendanceDate());
        response.setStatus(saved.getStatus());
        response.setEmployeeId(saved.getEmployee().getId());
        
        return response;
    
    }
    

    // Get All Attendance
    public List<Attendance> getAllAttendance() {

        return attendanceRepository.findAll();
    }

    // Get Attendance By Employee
    public List<Attendance> getAttendanceByEmployee(Long employeeId) {

        return attendanceRepository.findByEmployeeId(employeeId);
    }
    
    public List<Attendance> getAttendanceByDate(LocalDate date) {

        return attendanceRepository.findByAttendanceDate(date);
    }
    
    public AttendanceDTO checkIn(Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + employeeId));

        LocalDate today = LocalDate.now();

        if (attendanceRepository.existsByEmployeeIdAndAttendanceDate(employeeId, today)) {
            throw new RuntimeException("Attendance already marked today.");
        }

        Attendance attendance = new Attendance();

        LocalTime checkInTime = LocalTime.now();

        attendance.setEmployee(employee);
        attendance.setAttendanceDate(today);
        attendance.setCheckInTime(checkInTime);

        // Late Arrival Detection
        if (checkInTime.isAfter(LocalTime.of(10, 0))) {
            attendance.setStatus("LATE");
            attendance.setLate(true);
        } else {
            attendance.setStatus("PRESENT");
            attendance.setLate(false);
        }

        attendance.setHalfDay(false);
        
        Attendance saved = attendanceRepository.save(attendance);
        
     // =====================================================
     // CREATE CHECK-IN NOTIFICATION
     // =====================================================

     try {

         if ("LATE".equalsIgnoreCase(saved.getStatus())) {

             notificationService.createNotification(
                     employee.getId(),
                     "Late Check-In",
                     "You checked in at "
                             + saved.getCheckInTime()
                             + " on "
                             + saved.getAttendanceDate()
                             + ". Your attendance has been marked as LATE.",
                     "WARNING"
             );

         } else {

             notificationService.createNotification(
                     employee.getId(),
                     "Attendance Marked",
                     "You checked in successfully at "
                             + saved.getCheckInTime()
                             + " on "
                             + saved.getAttendanceDate()
                             + ".",
                     "SUCCESS"
             );
         }

     } catch (Exception e) {

         e.printStackTrace();
     }
     
        try {
            emailService.sendAttendanceEmail(
                    employee.getEmail(),
                    employee.getFirstName(),
                    saved.getAttendanceDate(),
                    saved.getStatus(),
                    saved.getCheckInTime(),
                    saved.getCheckOutTime(),
                    saved.getWorkingHours()
            );
        } catch (MessagingException e) {
            throw new RuntimeException(
                    "Attendance marked, but email notification could not be sent.",
                    e);
        }

        AttendanceDTO dto = new AttendanceDTO();
        dto.setId(saved.getId());
        dto.setEmployeeId(saved.getEmployee().getId());
        dto.setAttendanceDate(saved.getAttendanceDate());
        dto.setCheckInTime(saved.getCheckInTime());
        dto.setStatus(saved.getStatus());
        dto.setLate(saved.getLate());
        dto.setHalfDay(saved.getHalfDay());

        return dto;
    }
    
 // Employee Check-Out
    public AttendanceDTO checkOut(Long employeeId) {

        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, today)
                .orElseThrow(() ->
                        new RuntimeException("No check-in found for today."));

        if (attendance.getCheckOutTime() != null) {
            throw new RuntimeException("Employee has already checked out.");
        }

        if (attendance.getCheckInTime() == null) {
            throw new RuntimeException("Employee has not checked in yet.");
        }

        LocalTime checkOut = LocalTime.now();

        attendance.setCheckOutTime(checkOut);

        Duration duration = Duration.between(
                attendance.getCheckInTime(),
                checkOut);

        double hours = duration.toMinutes() / 60.0;

        attendance.setWorkingHours(hours);

        // Half-Day Detection
        if (hours < 4) {
            attendance.setStatus("HALF_DAY");
            attendance.setHalfDay(true);
        } else {
            attendance.setHalfDay(false);
        }
        
        Attendance updated = attendanceRepository.save(attendance);
        
     // =====================================================
     // CREATE CHECK-OUT NOTIFICATION
     // =====================================================

     try {

         if ("HALF_DAY".equalsIgnoreCase(updated.getStatus())) {

             notificationService.createNotification(
                     updated.getEmployee().getId(),
                     "Half-Day Attendance",
                     "You checked out at "
                             + updated.getCheckOutTime()
                             + ". Your working hours were "
                             + String.format(
                                     "%.2f",
                                     updated.getWorkingHours())
                             + " hours, so your attendance is marked as HALF DAY.",
                     "WARNING"
             );

         } else {

             notificationService.createNotification(
                     updated.getEmployee().getId(),
                     "Check-Out Successful",
                     "You checked out successfully at "
                             + updated.getCheckOutTime()
                             + ". Total working hours: "
                             + String.format(
                                     "%.2f",
                                     updated.getWorkingHours())
                             + " hours.",
                     "SUCCESS"
             );
         }

     } catch (Exception e) {

         e.printStackTrace();
     }
        
        try {
            emailService.sendAttendanceEmail(
                    updated.getEmployee().getEmail(),
                    updated.getEmployee().getFirstName(),
                    updated.getAttendanceDate(),
                    updated.getStatus(),
                    updated.getCheckInTime(),
                    updated.getCheckOutTime(),
                    updated.getWorkingHours()
            );
        } catch (MessagingException e) {
            throw new RuntimeException(
                    "Check-out successful, but email notification could not be sent.",
                    e);
        }

        AttendanceDTO dto = new AttendanceDTO();
        dto.setId(updated.getId());
        dto.setEmployeeId(updated.getEmployee().getId());
        dto.setAttendanceDate(updated.getAttendanceDate());
        dto.setCheckInTime(updated.getCheckInTime());
        dto.setCheckOutTime(updated.getCheckOutTime());
        dto.setWorkingHours(updated.getWorkingHours());
        dto.setStatus(updated.getStatus());
        dto.setLate(updated.getLate());
        dto.setHalfDay(updated.getHalfDay());
        

        return dto;
    }
    
    public List<Attendance> getAttendanceByEmployeeAndDateRange(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate) {

        return attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(
                        employeeId,
                        startDate,
                        endDate);

    }
    
    public AttendanceSummaryDTO getAttendanceSummary() {

        long present = attendanceRepository.countByStatus("PRESENT");

        long absent = attendanceRepository.countByStatus("ABSENT");

        long halfDay = attendanceRepository.countByHalfDayTrue();

        long late = attendanceRepository.countByLateTrue();

        return new AttendanceSummaryDTO(
                present,
                absent,
                halfDay,
                late);

    }
    
 // Attendance Dashboard
    public AttendanceDashboardDTO getAttendanceDashboard() {

        LocalDate today = LocalDate.now();

        long totalAttendance =
                attendanceRepository.count();

        long todayPresent =
                attendanceRepository.countByAttendanceDateAndStatus(
                        today,
                        "PRESENT"
                );

        long todayLate =
                attendanceRepository.countByAttendanceDateAndStatus(
                        today,
                        "LATE"
                );

        long todayHalfDay =
                attendanceRepository.countByAttendanceDateAndStatus(
                        today,
                        "HALF_DAY"
                );

        // Total employees
        long totalEmployees =
                employeeRepository.count();

        // Employees who have no attendance record today
        long todayAbsent =
                totalEmployees -
                (todayPresent +
                 todayLate +
                 todayHalfDay);

        todayAbsent =
                Math.max(todayAbsent, 0);

        long totalToday =
                todayPresent +
                todayAbsent +
                todayLate +
                todayHalfDay;

        double attendancePercentage = 0.0;

        if (totalToday > 0) {

        	double attendedCount =
        	        todayPresent +
        	        todayLate +
        	        (todayHalfDay * 0.5);

        	attendancePercentage =
        	        (attendedCount / totalToday) * 100;

        	attendancePercentage =
        	        Math.round(attendancePercentage * 10.0) / 10.0;

            attendancePercentage =
                    Math.round(
                        attendancePercentage * 10.0
                    ) / 10.0;
        }

        AttendanceDashboardDTO dto =
                new AttendanceDashboardDTO();

        dto.setTotalAttendance(totalAttendance);
        dto.setTodayPresent(todayPresent);
        dto.setTodayAbsent(todayAbsent);
        dto.setTodayLate(todayLate);
        dto.setTodayHalfDay(todayHalfDay);
        dto.setAttendancePercentage(
                attendancePercentage
        );

        return dto;
    }
    
    public List<Employee> getTodayAbsentEmployees() {

        LocalDate today = LocalDate.now();

        List<Employee> employees = employeeRepository.findAll();

        List<Long> presentEmployeeIds = attendanceRepository
                .findByAttendanceDate(today)
                .stream()
                .map(attendance -> attendance.getEmployee().getId())
                .toList();

        return employees.stream()
                .filter(employee ->
                        !presentEmployeeIds.contains(employee.getId()))
                .toList();
    }
    
    
}