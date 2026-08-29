package com.employee.dto;

public class DepartmentCountDTO {

    private String department;
    private Long count;

    public DepartmentCountDTO() {
    }

    public DepartmentCountDTO(String department, Long count) {
        this.department = department;
        this.count = count;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}