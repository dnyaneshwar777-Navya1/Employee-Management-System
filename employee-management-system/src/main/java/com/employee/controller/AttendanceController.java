package com.employee.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.employee.dto.AttendanceDTO;
import com.employee.dto.AttendanceDashboardDTO;
import com.employee.dto.AttendanceSummaryDTO;
import com.employee.entity.Attendance;
import com.employee.entity.Employee;
import com.employee.service.AttendanceService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/attendance")
@Tag(name = "Employee Controller", description = "Employee Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // Mark Attendance
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceDTO markAttendance(
            @Valid @RequestBody AttendanceDTO attendanceDTO) {

        return attendanceService.markAttendance(attendanceDTO);
    }

    // Get All Attendance
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping
    public List<Attendance> getAllAttendance() {

        return attendanceService.getAllAttendance();
    }

    // Get Attendance By Employee
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/employee/{employeeId}")
    public List<Attendance> getAttendanceByEmployee(
            @PathVariable Long employeeId) {

        return attendanceService.getAttendanceByEmployee(employeeId);
    }
    
	/*@PreAuthorize("hasAnyRole('ADMIN','USER')")
	@GetMapping("/date/{date}")
	public List<Attendance> getAttendanceByDate(
	        @PathVariable LocalDate date) {
	
	    return attendanceService.getAttendanceByDate(date);
	}*/
    
    @PostMapping("/checkin/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public AttendanceDTO checkIn(
            @PathVariable Long employeeId) {

        return attendanceService.checkIn(employeeId);
    }
    
    @PostMapping("/checkout/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public AttendanceDTO checkOut(
            @PathVariable Long employeeId) {

        return attendanceService.checkOut(employeeId);
    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/date/{date}")
    public List<Attendance> getAttendanceByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return attendanceService.getAttendanceByDate(date);
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    //@GetMapping("/employee/{id}")
    @GetMapping("/employee/{id}/date-range")
    public List<Attendance> getAttendanceBetweenDates(

            @PathVariable Long id,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return attendanceService
                .getAttendanceByEmployeeAndDateRange(
                        id,
                        startDate,
                        endDate);

    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/summary")
    public AttendanceSummaryDTO getSummary() {

        return attendanceService.getAttendanceSummary();

    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/dashboard")
    public AttendanceDashboardDTO getDashboard() {

        return attendanceService.getAttendanceDashboard();

    }
    
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/absent/today")
    public List<Employee> getTodayAbsentEmployees() {

        return attendanceService.getTodayAbsentEmployees();
    }

}