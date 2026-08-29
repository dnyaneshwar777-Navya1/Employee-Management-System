package com.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.employee.dto.DepartmentCountDTO;
import com.employee.dto.EmployeeDTO;
import com.employee.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	Optional<Employee> findByEmail(String email);

	EmployeeDTO save(EmployeeDTO employeeDTO);
	List<Employee> findByDepartment(String department);
	
	 List<Employee> findBysalaryBetween(Double minSalary, Double maxSalary);
	 @Query("SELECT COUNT(e) FROM Employee e")
	 Long getTotalEmployees();

	 @Query("SELECT COUNT(DISTINCT e.department) FROM Employee e")
	 Long getTotalDepartments();

	 @Query("SELECT SUM(e.salary) FROM Employee e")
	 Double getTotalSalary();

	 @Query("SELECT AVG(e.salary) FROM Employee e")
	 Double getAverageSalary();
	 
	 @Query("""
		       SELECT new com.employee.dto.DepartmentCountDTO(
		           e.department,
		           COUNT(e)
		       )
		       FROM Employee e
		       GROUP BY e.department
		       """)
		List<DepartmentCountDTO> getDepartmentWiseCount();
	 
	 List<Employee> findAllByOrderBySalaryDesc(Pageable pageable);
	

	 List<Employee> findAllByOrderByIdDesc(Pageable pageable);
	 
	 //List<JoiningTrendDTO> getEmployeeJoiningTrend();
	 
	 Page<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
		        String firstName,
		        String lastName,
		        String email,
		        String department,
		        Pageable pageable
		);
	 
	 
}