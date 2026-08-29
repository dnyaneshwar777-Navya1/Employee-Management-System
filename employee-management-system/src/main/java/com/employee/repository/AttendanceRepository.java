package com.employee.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.employee.entity.Attendance;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEmployeeId(Long employeeId);

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    Optional<Attendance> findByEmployeeIdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate);

    boolean existsByEmployeeIdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate);

    // ==============================
    // GENERAL ATTENDANCE COUNTS
    // ==============================

    long countByStatus(String status);

    long countByLateTrue();

    long countByHalfDayTrue();

    // ==============================
    // DATE RANGE
    // ==============================

    List<Attendance> findByEmployeeIdAndAttendanceDateBetween(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate);

    // ==============================
    // DASHBOARD COUNTS
    // ==============================

    long countByAttendanceDateAndStatus(
            LocalDate attendanceDate,
            String status);

    // ==============================
    // DELETE EMPLOYEE ATTENDANCE
    // ==============================

    void deleteByEmployeeId(Long employeeId);
    
    
    List<Attendance> findByAttendanceDateAndStatus(
            LocalDate attendanceDate,
            String status
    );
}