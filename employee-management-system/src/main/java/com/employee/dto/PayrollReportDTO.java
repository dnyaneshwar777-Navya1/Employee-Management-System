package com.employee.dto;

public class PayrollReportDTO {

    private String month;
    private Integer year;
    private Long totalEmployees;
    private Double totalSalaryPaid;
    private Double averageSalary;
    private Double highestSalary;
    private Double lowestSalary;

    public PayrollReportDTO() {
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Long getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(Long totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public Double getTotalSalaryPaid() {
        return totalSalaryPaid;
    }

    public void setTotalSalaryPaid(Double totalSalaryPaid) {
        this.totalSalaryPaid = totalSalaryPaid;
    }

    public Double getAverageSalary() {
        return averageSalary;
    }

    public void setAverageSalary(Double averageSalary) {
        this.averageSalary = averageSalary;
    }

    public Double getHighestSalary() {
        return highestSalary;
    }

    public void setHighestSalary(Double highestSalary) {
        this.highestSalary = highestSalary;
    }

    public Double getLowestSalary() {
        return lowestSalary;
    }

    public void setLowestSalary(Double lowestSalary) {
        this.lowestSalary = lowestSalary;
    }
}