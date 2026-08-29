package com.employee.dto;

public class DashboardDTO {

    private Long totalEmployees;
   

	private Long totalDepartments;
    private Long presentToday;
    private Long absentToday;
    private Double totalSalary;
    private Double AverageSalary;

    public DashboardDTO() {
    }

    public DashboardDTO(Long totalEmployees,
                        Long totalDepartments,
                        Long presentToday,
                        Long absentToday,
                        Double totalSalary) {
        this.totalEmployees = totalEmployees;
        this.totalDepartments = totalDepartments;
        this.presentToday = presentToday;
        this.absentToday = absentToday;
        this.totalSalary = totalSalary;
    }

    public Long getTotalEmployees() {
        return totalEmployees;
    }

    public void setTotalEmployees(Long totalEmployees) {
        this.totalEmployees = totalEmployees;
    }

    public Long getTotalDepartments() {
        return totalDepartments;
    }

    public void setTotalDepartments(Long totalDepartments) {
        this.totalDepartments = totalDepartments;
    }

    public Long getPresentToday() {
        return presentToday;
    }

    public void setPresentToday(Long presentToday) {
        this.presentToday = presentToday;
    }

    public Long getAbsentToday() {
        return absentToday;
    }

    public void setAbsentToday(Long absentToday) {
        this.absentToday = absentToday;
    }

    public Double getTotalSalary() {
        return totalSalary;
    }

    public void setTotalSalary(Double totalSalary) {
        this.totalSalary = totalSalary;
    }
    public Double getAverageSalary() {
		return AverageSalary;
	}

	public void setAverageSalary(Double AverageSalary) {
		this.AverageSalary = AverageSalary;
	}
}