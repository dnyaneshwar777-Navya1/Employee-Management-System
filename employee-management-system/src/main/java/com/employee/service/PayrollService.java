package com.employee.service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.employee.dto.PayrollDTO;
import com.employee.dto.PayrollReportDTO;
import com.employee.dto.SalarySlipDTO;
import com.employee.entity.Employee;
import com.employee.entity.Payroll;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.exception.PayrollNotFoundException;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.PayrollRepository;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final EmailService emailService;
    private final PdfService pdfService;
    private final NotificationService notificationService;

    public PayrollService(
            PayrollRepository payrollRepository,
            EmployeeRepository employeeRepository,
            ModelMapper modelMapper,
            EmailService emailService,
            PdfService pdfService,
            NotificationService notificationService) {

        this.payrollRepository = payrollRepository;
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
        this.emailService = emailService;
        this.pdfService = pdfService;
        this.notificationService = notificationService;
    }

    // =========================================================
    // GENERATE PAYROLL
    // =========================================================

    public PayrollDTO generatePayroll(PayrollDTO dto) {

        Employee employee = employeeRepository
                .findById(dto.getEmployeeId())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : "
                                        + dto.getEmployeeId()));

        String month = dto.getMonth().toUpperCase();

        // Check duplicate payroll
        payrollRepository
                .findByEmployeeIdAndMonthAndYear(
                        dto.getEmployeeId(),
                        month,
                        dto.getYear())
                .ifPresent(p -> {
                    throw new RuntimeException(
                            "Payroll already generated for this employee.");
                });

        Payroll payroll = new Payroll();

        payroll.setEmployee(employee);

        // Basic salary comes directly from Employee
        double basicSalary = employee.getSalary();

        payroll.setBasicSalary(basicSalary);
        payroll.setBonus(dto.getBonus());
        payroll.setDeductions(dto.getDeductions());

        // Net Salary = Basic + Bonus - Deductions
        double netSalary =
                basicSalary
                        + dto.getBonus()
                        - dto.getDeductions();

        payroll.setNetSalary(netSalary);

        payroll.setMonth(month);
        payroll.setYear(dto.getYear());
        payroll.setGeneratedDate(LocalDate.now());

        Payroll savedPayroll = payrollRepository.save(payroll);
        
     // =====================================================
     // CREATE PAYROLL NOTIFICATION
     // =====================================================

     try {

         notificationService.createNotification(
                 savedPayroll.getEmployee().getId(),
                 "Payroll Generated",
                 "Your payroll for "
                         + savedPayroll.getMonth()
                         + " "
                         + savedPayroll.getYear()
                         + " has been generated successfully. "
                         + "Net salary: ₹"
                         + savedPayroll.getNetSalary(),
                 "SUCCESS"
         );

     } catch (Exception e) {

         e.printStackTrace();
     }

        // =====================================================
        // SEND PAYROLL EMAIL
        // =====================================================

        try {

            emailService.sendPayrollGeneratedEmail(
                    savedPayroll.getEmployee().getEmail(),
                    savedPayroll.getEmployee().getFirstName(),
                    savedPayroll.getMonth(),
                    savedPayroll.getYear(),
                    savedPayroll.getNetSalary());

        } catch (Exception e) {

            e.printStackTrace();
        }

        // =====================================================
        // GENERATE PDF + SEND ATTACHMENT
        // =====================================================

        try {

            File salarySlip =
                    pdfService.generateSalarySlip(savedPayroll);

            emailService.sendPayrollWithAttachment(
                    savedPayroll.getEmployee().getEmail(),
                    savedPayroll.getEmployee().getFirstName(),
                    salarySlip);

        } catch (Exception e) {

            e.printStackTrace();
        }

        return convertToDTO(savedPayroll);
    }

    // =========================================================
    // GET ALL PAYROLL
    // =========================================================

    public List<Payroll> getAllPayroll() {

        return payrollRepository.findAll();
    }

    // =========================================================
    // GET PAYROLL BY EMPLOYEE
    // =========================================================

    public List<Payroll> getPayrollByEmployee(Long employeeId) {

        return payrollRepository.findByEmployeeId(employeeId);
    }

    // =========================================================
    // GET PAYROLL BY MONTH
    // =========================================================

    public List<Payroll> getPayrollByMonth(String month) {

        return payrollRepository.findByMonth(
                month.toUpperCase());
    }

    // =========================================================
    // GET PAYROLL BY YEAR
    // =========================================================

    public List<Payroll> getPayrollByYear(Integer year) {

        return payrollRepository.findByYear(year);
    }

    // =========================================================
    // GET PAYROLL BY EMPLOYEE + MONTH + YEAR
    // =========================================================

    public PayrollDTO getPayroll(
            Long employeeId,
            String month,
            Integer year) {

        Payroll payroll =
                payrollRepository
                        .findByEmployeeIdAndMonthAndYear(
                                employeeId,
                                month.toUpperCase(),
                                year)
                        .orElseThrow(() ->
                                new PayrollNotFoundException(
                                        "Payroll not found"));

        return convertToDTO(payroll);
    }

    // =========================================================
    // GET PAYROLL ENTITY
    // Used for PDF download
    // =========================================================

    public Payroll getPayrollEntity(
            Long employeeId,
            String month,
            Integer year) {

        return payrollRepository
                .findByEmployeeIdAndMonthAndYear(
                        employeeId,
                        month.toUpperCase(),
                        year)
                .orElseThrow(() ->
                        new PayrollNotFoundException(
                                "Payroll not found"));
    }

    // =========================================================
    // TOTAL SALARY PAID
    // =========================================================

    public Double getTotalSalaryPaid() {

        return payrollRepository
                .findAll()
                .stream()
                .mapToDouble(Payroll::getNetSalary)
                .sum();
    }

    // =========================================================
    // PAYROLL COUNT
    // =========================================================

    public Long getPayrollCount() {

        return payrollRepository.count();
    }

    // =========================================================
    // CONVERT ENTITY TO DTO
    // =========================================================

    private PayrollDTO convertToDTO(Payroll payroll) {

        PayrollDTO dto =
                modelMapper.map(
                        payroll,
                        PayrollDTO.class);

        dto.setEmployeeId(
                payroll.getEmployee().getId());

        return dto;
    }

    // =========================================================
    // GENERATE SALARY SLIP DTO
    // =========================================================

    public SalarySlipDTO generateSalarySlip(
            Long employeeId,
            String month,
            Integer year) {

        Payroll payroll =
                getPayrollEntity(
                        employeeId,
                        month,
                        year);

        SalarySlipDTO dto =
                new SalarySlipDTO();

        dto.setEmployeeId(
                payroll.getEmployee().getId());

        dto.setEmployeeName(
                payroll.getEmployee().getFirstName()
                        + " "
                        + payroll.getEmployee().getLastName());

        dto.setDepartment(
                payroll.getEmployee().getDepartment());

        dto.setBasicSalary(
                payroll.getBasicSalary());

        dto.setBonus(
                payroll.getBonus());

        dto.setDeductions(
                payroll.getDeductions());

        dto.setNetSalary(
                payroll.getNetSalary());

        dto.setMonth(
                payroll.getMonth());

        dto.setYear(
                payroll.getYear());

        dto.setGeneratedDate(
                payroll.getGeneratedDate());

        return dto;
    }

    // =========================================================
    // GENERATE SALARY SLIP PDF
    // Used by Controller /salary-slip/pdf
    // =========================================================

    public ByteArrayInputStream generateSalarySlipPdf(
            Payroll payroll) throws Exception {

        File pdfFile =
                pdfService.generateSalarySlip(payroll);

        byte[] pdfBytes =
                Files.readAllBytes(
                        pdfFile.toPath());

        return new ByteArrayInputStream(
                pdfBytes);
    }

    // =========================================================
    // PAYROLL REPORTdone 
    // =========================================================

    public List<Payroll> getPayrollReport(
            String month,
            Integer year) {

        return payrollRepository
                .findByMonthAndYear(
                        month.toUpperCase(),
                        year);
    }

    // =========================================================
    // PAYROLL STATISTICS
    // =========================================================

   public PayrollReportDTO getPayrollStatistics(
        String month,
        Integer year) {

    List<Payroll> payrollList =
            payrollRepository.findByMonthAndYear(
                    month.toUpperCase(),
                    year);

    PayrollReportDTO report =
            new PayrollReportDTO();

    report.setMonth(month.toUpperCase());
    report.setYear(year);

    // No payroll records for this month/year
    if (payrollList.isEmpty()) {

        report.setTotalEmployees(0L);
        report.setTotalSalaryPaid(0.0);
        report.setAverageSalary(0.0);
        report.setHighestSalary(0.0);
        report.setLowestSalary(0.0);

        return report;
    }

    // Total employees
    report.setTotalEmployees(
            (long) payrollList.size());

    // Total salary
    double totalSalary =
            payrollList.stream()
                    .mapToDouble(Payroll::getNetSalary)
                    .sum();

    report.setTotalSalaryPaid(totalSalary);

    // Average salary
    double averageSalary =
            payrollList.stream()
                    .mapToDouble(Payroll::getNetSalary)
                    .average()
                    .orElse(0.0);

    report.setAverageSalary(averageSalary);

    // Highest salary
    double highestSalary =
            payrollList.stream()
                    .mapToDouble(Payroll::getNetSalary)
                    .max()
                    .orElse(0.0);

    report.setHighestSalary(highestSalary);

    // Lowest salary
    double lowestSalary =
            payrollList.stream()
                    .mapToDouble(Payroll::getNetSalary)
                    .min()
                    .orElse(0.0);

    report.setLowestSalary(lowestSalary);

    return report;
}

    // =========================================================
    // EMPLOYEE SALARY HISTORY
    // =========================================================

    public List<PayrollDTO> getEmployeeSalaryHistory(
            Long employeeId) {

        // Check employee exists
        employeeRepository
                .findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : "
                                        + employeeId));

        List<Payroll> payrollList =
                payrollRepository
                        .findByEmployeeIdOrderByYearDescMonthDesc(
                                employeeId);

        return payrollList
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // =========================================================
    // PAYROLL BY MONTH + YEAR
    // Used for Excel/PDF report
    // =========================================================

    public List<Payroll> getPayrollByMonthAndYear(
            String month,
            Integer year) {

        return payrollRepository
                .findByMonthAndYear(
                        month.toUpperCase(),
                        year);
    }
}