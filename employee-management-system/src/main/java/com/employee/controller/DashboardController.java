package com.employee.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.employee.dto.ActivityDTO;
import com.employee.dto.DashboardDTO;
import com.employee.dto.DashboardStatisticsDTO;
import com.employee.dto.DepartmentCountDTO;
import com.employee.dto.JoiningTrendDTO;
import com.employee.dto.RecentEmployeeDTO;
import com.employee.dto.SalaryDistributionDTO;
import com.employee.dto.TopSalaryDTO;
import com.employee.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public DashboardDTO getDashboardSummary() {

        return dashboardService.getDashboardSummary();
    }
    
    @GetMapping("/department-count")
    public List<DepartmentCountDTO> getDepartmentCount() {

        return dashboardService.getDepartmentWiseCount();
    }
    
    @GetMapping("/top-salary")
    public List<TopSalaryDTO> getTopSalaryEmployees() {

        return dashboardService.getTopSalaryEmployees();
    }
    @GetMapping("/recent")
    public List<RecentEmployeeDTO> getRecentEmployees() {

        return dashboardService.getRecentEmployees();
    }
    
    @GetMapping("/statistics")
    public DashboardStatisticsDTO getStatistics() {

        return dashboardService.getStatistics();
    }
    
    @GetMapping("/salary-distribution")
    public List<SalaryDistributionDTO> getSalaryDistribution() {

        return dashboardService.getSalaryDistribution();
    }
    
	 @GetMapping("/joining-trend")
	public ResponseEntity<List<JoiningTrendDTO>> getJoiningTrend() {
	
	    return ResponseEntity.ok(
	            dashboardService.getEmployeeJoiningTrend()
	    );
	
	}
	 
	 @GetMapping("/recent-activities")
	 public List<ActivityDTO> getRecentActivities() {

	     return dashboardService.getRecentActivities();

	 }
	/*@GetMapping("/joining-trend")
	public List<JoiningTrendDTO> getJoiningTrend() {
	    return employeeService.getEmployeeJoiningTrend();
	}*/
}