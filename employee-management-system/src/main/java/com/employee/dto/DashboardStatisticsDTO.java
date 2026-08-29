package com.employee.dto;

import lombok.Data;

@Data
public class DashboardStatisticsDTO {

    private long totalEmployees;

    private long totalDepartments;

    private double totalSalary;

    private double averageSalary;

    private double highestSalary;

    private double lowestSalary;
}