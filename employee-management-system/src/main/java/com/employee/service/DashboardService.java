package com.employee.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.employee.dto.ActivityDTO;
import com.employee.dto.DashboardDTO;
import com.employee.dto.DashboardStatisticsDTO;
import com.employee.dto.DepartmentCountDTO;
import com.employee.dto.JoiningTrendDTO;
import com.employee.dto.RecentEmployeeDTO;
import com.employee.dto.SalaryDistributionDTO;
import com.employee.dto.TopSalaryDTO;
import com.employee.entity.AuditLog;
import com.employee.entity.Employee;
import com.employee.repository.AttendanceRepository;
import com.employee.repository.AuditLogRepository;
import com.employee.repository.EmployeeRepository;

@Service
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
	private ModelMapper modelMapper;
	private final AuditLogRepository auditLogRepository;
   // private final EmployeeRepository employeeRepository;
    public DashboardService(EmployeeRepository employeeRepository,
            AttendanceRepository attendanceRepository,
            ModelMapper modelMapper,
            AuditLogRepository auditLogRepository) {

this.employeeRepository = employeeRepository;
this.attendanceRepository = attendanceRepository;
this.modelMapper = modelMapper;
this.auditLogRepository = auditLogRepository;
}

    public DashboardDTO getDashboardSummary() {

        DashboardDTO dto = new DashboardDTO();

        dto.setTotalEmployees(employeeRepository.getTotalEmployees());

        dto.setTotalDepartments(employeeRepository.getTotalDepartments());

        dto.setTotalSalary(employeeRepository.getTotalSalary());

        dto.setAverageSalary(employeeRepository.getAverageSalary());
        
        LocalDate today = LocalDate.now();

        dto.setPresentToday(
        	    attendanceRepository.countByAttendanceDateAndStatus(
        	        LocalDate.now(),
        	        "Present"
        	    )
        	);

        	dto.setAbsentToday(
        	    attendanceRepository.countByAttendanceDateAndStatus(
        	        LocalDate.now(),
        	        "Absent"
        	    )
        	);
        return dto;
    }
    
    public List<DepartmentCountDTO> getDepartmentWiseCount() {

        return employeeRepository.getDepartmentWiseCount();
    }
    
    public List<TopSalaryDTO> getTopSalaryEmployees() {

        return employeeRepository
                .findAllByOrderBySalaryDesc(PageRequest.of(0, 5))
                .stream()
                .map(employee -> new TopSalaryDTO(
                        employee.getId(),
                        employee.getFirstName(),
                        employee.getDepartment(),
                        employee.getSalary()))
                .toList();
    }
    
    public List<RecentEmployeeDTO> getRecentEmployees() {

        return employeeRepository
                .findAllByOrderByIdDesc(PageRequest.of(0, 5))
                .stream()
                .map(employee -> new RecentEmployeeDTO(
                        employee.getId(),
                        employee.getFirstName(),
                        employee.getLastName(),
                        employee.getDepartment()))
                .toList();
    }
    
    public DashboardStatisticsDTO getStatistics() {

        List<Employee> employees = employeeRepository.findAll();

        DashboardStatisticsDTO dto = new DashboardStatisticsDTO();

        dto.setTotalEmployees(employees.size());

        dto.setTotalDepartments(
                employees.stream()
                        .map(Employee::getDepartment)
                        .distinct()
                        .count());

        dto.setTotalSalary(
                employees.stream()
                        .mapToDouble(Employee::getSalary)
                        .sum());

        dto.setAverageSalary(
                employees.stream()
                        .mapToDouble(Employee::getSalary)
                        .average()
                        .orElse(0));

        dto.setHighestSalary(
                employees.stream()
                        .mapToDouble(Employee::getSalary)
                        .max()
                        .orElse(0));

        dto.setLowestSalary(
                employees.stream()
                        .mapToDouble(Employee::getSalary)
                        .min()
                        .orElse(0));

        return dto;
    }
    public List<SalaryDistributionDTO> getSalaryDistribution() {

        List<Employee> employees = employeeRepository.findAll();

        long low = employees.stream()
                .filter(e -> e.getSalary() <= 30000)
                .count();

        long medium = employees.stream()
                .filter(e -> e.getSalary() > 30000 &&
                             e.getSalary() <= 60000)
                .count();

        long high = employees.stream()
                .filter(e -> e.getSalary() > 60000 &&
                             e.getSalary() <= 90000)
                .count();

        long veryHigh = employees.stream()
                .filter(e -> e.getSalary() > 90000)
                .count();

        return List.of(
                new SalaryDistributionDTO("0 - 30000", low),
                new SalaryDistributionDTO("30001 - 60000", medium),
                new SalaryDistributionDTO("60001 - 90000", high),
                new SalaryDistributionDTO("90001+", veryHigh)
        );
    }

	/*public @Nullable Object getEmployeeJoiningTrend() {
		// TODO Auto-generated method stub
		return null;
	}*/
    
	public List<JoiningTrendDTO> getEmployeeJoiningTrend() {
	
	    List<Employee> employees = employeeRepository.findAll();
	
	    Map<String, Long> monthCount = employees.stream()
	            .filter(e -> e.getJoiningDate() != null)
	            .collect(Collectors.groupingBy(
	                    e -> e.getJoiningDate()
	                            .getMonth()
	                            .getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
	                    Collectors.counting()
	            ));
	
	    return monthCount.entrySet()
	            .stream()
	            .map(e -> new JoiningTrendDTO(e.getKey(), e.getValue()))
	            .toList();
	}
	
	public List<ActivityDTO> getRecentActivities() {

	    List<AuditLog> logs =
	            auditLogRepository.findTop5ByOrderByCreatedAtDesc();

	    return logs.stream()
	            .map(log -> new ActivityDTO(
	                    getIcon(log.getAction()),
	                    getColor(log.getAction()),
	                    getTitle(log),
	                    log.getDescription(),
	                    getTimeAgo(log.getCreatedAt())
	            ))
	            .toList();
	}
    
	private String getIcon(String action) {

	    return switch (action.toUpperCase()) {

	        case "CREATE" -> "user-plus";

	        case "UPDATE" -> "edit";

	        case "DELETE" -> "trash";

	        case "UPLOAD_IMAGE" -> "image";

	        case "UPLOAD_RESUME" -> "file";

	        default -> "activity";
	    };
	}
    
	private String getColor(String action) {

	    return switch (action.toUpperCase()) {

	        case "CREATE" -> "primary";

	        case "UPDATE" -> "success";

	        case "DELETE" -> "danger";

	        case "UPLOAD_IMAGE" -> "info";

	        case "UPLOAD_RESUME" -> "warning";

	        default -> "secondary";
	    };
	}
   
	private String getTitle(AuditLog log) {

	    return switch (log.getAction().toUpperCase()) {

	        case "CREATE" -> "New " + log.getModule() + " Added";

	        case "UPDATE" -> log.getModule() + " Updated";

	        case "DELETE" -> log.getModule() + " Deleted";

	        case "UPLOAD_IMAGE" -> "Profile Image Updated";

	        case "UPLOAD_RESUME" -> "Resume Uploaded";

	        default -> log.getAction();
	    };
	}
	
	private String getTimeAgo(LocalDateTime createdAt) {

	    if (createdAt == null) {
	        return "";
	    }

	    Duration duration =
	            Duration.between(createdAt, LocalDateTime.now());

	    long minutes = duration.toMinutes();

	    if (minutes < 1) {
	        return "Just now";
	    }

	    if (minutes < 60) {
	        return minutes + " min ago";
	    }

	    long hours = minutes / 60;

	    if (hours < 24) {
	        return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
	    }

	    long days = hours / 24;

	    return days + " day" + (days > 1 ? "s" : "") + " ago";
	}
}