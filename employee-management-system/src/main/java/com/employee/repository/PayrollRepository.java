package com.employee.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.employee.entity.Payroll;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    // Get payrolls of an employee
    List<Payroll> findByEmployeeId(Long employeeId);

    // Get payrolls by month
    List<Payroll> findByMonth(String month);

    // Get payrolls by year
    List<Payroll> findByYear(Integer year);

    // Get payroll by employee, month and year
    Optional<Payroll> findByEmployeeIdAndMonthAndYear(
            Long employeeId,
            String month,
            Integer year);
    
    List<Payroll> findByMonthAndYear(String month, Integer year);
    
    List<Payroll> findByEmployeeIdOrderByYearDescMonthDesc(Long employeeId);
}