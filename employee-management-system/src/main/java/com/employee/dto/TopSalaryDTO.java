package com.employee.dto;

public class TopSalaryDTO {

    private Long id;
    private String firstName;
    private String department;
    private Double salary;

    public TopSalaryDTO() {
    }

    public TopSalaryDTO(Long id,
                        String firstName,
                        String department,
                        Double salary) {
        this.id = id;
        this.firstName = firstName;
        this.department = department;
        this.salary = salary;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }
}