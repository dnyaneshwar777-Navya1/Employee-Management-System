package com.employee.dto;

public class AttendanceSummaryDTO {

    private long totalPresent;
    private long totalAbsent;
    private long totalHalfDay;
    private long totalLate;

    public AttendanceSummaryDTO() {
    }

    public AttendanceSummaryDTO(long totalPresent,
                                long totalAbsent,
                                long totalHalfDay,
                                long totalLate) {
        this.totalPresent = totalPresent;
        this.totalAbsent = totalAbsent;
        this.totalHalfDay = totalHalfDay;
        this.totalLate = totalLate;
    }

    public long getTotalPresent() {
        return totalPresent;
    }

    public void setTotalPresent(long totalPresent) {
        this.totalPresent = totalPresent;
    }

    public long getTotalAbsent() {
        return totalAbsent;
    }

    public void setTotalAbsent(long totalAbsent) {
        this.totalAbsent = totalAbsent;
    }

    public long getTotalHalfDay() {
        return totalHalfDay;
    }

    public void setTotalHalfDay(long totalHalfDay) {
        this.totalHalfDay = totalHalfDay;
    }

    public long getTotalLate() {
        return totalLate;
    }

    public void setTotalLate(long totalLate) {
        this.totalLate = totalLate;
    }
}