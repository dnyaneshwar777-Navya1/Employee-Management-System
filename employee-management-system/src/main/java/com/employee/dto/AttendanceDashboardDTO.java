package com.employee.dto;

public class AttendanceDashboardDTO {

    private long totalAttendance;

    private long todayPresent;

    private long todayAbsent;

    private long todayLate;

    private long todayHalfDay;

    private double attendancePercentage;

    public AttendanceDashboardDTO() {
    }

    public long getTotalAttendance() {
        return totalAttendance;
    }

    public void setTotalAttendance(long totalAttendance) {
        this.totalAttendance = totalAttendance;
    }

    public long getTodayPresent() {
        return todayPresent;
    }

    public void setTodayPresent(long todayPresent) {
        this.todayPresent = todayPresent;
    }

    public long getTodayAbsent() {
        return todayAbsent;
    }

    public void setTodayAbsent(long todayAbsent) {
        this.todayAbsent = todayAbsent;
    }

    public long getTodayLate() {
        return todayLate;
    }

    public void setTodayLate(long todayLate) {
        this.todayLate = todayLate;
    }

    public long getTodayHalfDay() {
        return todayHalfDay;
    }

    public void setTodayHalfDay(long todayHalfDay) {
        this.todayHalfDay = todayHalfDay;
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
}