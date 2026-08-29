package com.employee.controller;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.employee.dto.PayrollDTO;
import com.employee.dto.PayrollReportDTO;
import com.employee.dto.SalarySlipDTO;
import com.employee.entity.Payroll;
import com.employee.export.PayrollExcelExporter;
import com.employee.export.PayrollPdfExporter;
import com.employee.service.PayrollService;
import com.lowagie.text.DocumentException;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payroll")
@Tag(
    name = "Payroll Controller",
    description = "Payroll Management APIs"
)
@SecurityRequirement(name = "Bearer Authentication")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    // =========================================================
    // GENERATE PAYROLL
    // =========================================================

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PayrollDTO generatePayroll(
            @Valid @RequestBody PayrollDTO payrollDTO) {

        return payrollService.generatePayroll(payrollDTO);
    }

    // =========================================================
    // GET ALL PAYROLL
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping
    public List<Payroll> getAllPayroll() {

        return payrollService.getAllPayroll();
    }

    // =========================================================
    // GET PAYROLL BY EMPLOYEE
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/employee/{employeeId}")
    public List<Payroll> getPayrollByEmployee(
            @PathVariable Long employeeId) {

        return payrollService.getPayrollByEmployee(employeeId);
    }

    // =========================================================
    // GET PAYROLL BY MONTH
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/month/{month}")
    public List<Payroll> getPayrollByMonth(
            @PathVariable String month) {

        return payrollService.getPayrollByMonth(month);
    }

    // =========================================================
    // GET PAYROLL BY YEAR
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/year/{year}")
    public List<Payroll> getPayrollByYear(
            @PathVariable Integer year) {

        return payrollService.getPayrollByYear(year);
    }

    // =========================================================
    // SEARCH PAYROLL
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/search")
    public PayrollDTO getPayroll(
            @RequestParam Long employeeId,
            @RequestParam String month,
            @RequestParam Integer year) {

        return payrollService.getPayroll(
                employeeId,
                month,
                year);
    }

    // =========================================================
    // TOTAL SALARY PAID
    // =========================================================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/total-salary")
    public Double getTotalSalaryPaid() {

        return payrollService.getTotalSalaryPaid();
    }

    // =========================================================
    // PAYROLL COUNT
    // =========================================================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/count")
    public Long getPayrollCount() {

        return payrollService.getPayrollCount();
    }

    // =========================================================
    // SALARY SLIP
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/salary-slip")
    public SalarySlipDTO getSalarySlip(
            @RequestParam Long employeeId,
            @RequestParam String month,
            @RequestParam Integer year) {

        return payrollService.generateSalarySlip(
                employeeId,
                month,
                year);
    }

    // =========================================================
    // DOWNLOAD SALARY SLIP PDF
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/salary-slip/pdf")
    public ResponseEntity<InputStreamResource> downloadSalarySlipPdf(

            @RequestParam Long employeeId,
            @RequestParam String month,
            @RequestParam Integer year)

            throws Exception {

        Payroll payroll =
                payrollService.getPayrollEntity(
                        employeeId,
                        month,
                        year);

        ByteArrayInputStream in =
                payrollService.generateSalarySlipPdf(
                        payroll);

        HttpHeaders headers =
                new HttpHeaders();

        headers.add(
                "Content-Disposition",
                "attachment; filename=Salary_Slip_"
                        + employeeId
                        + "_"
                        + month.toUpperCase()
                        + "_"
                        + year
                        + ".pdf"
        );

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(
                        MediaType.APPLICATION_PDF)
                .body(
                        new InputStreamResource(in));
    }

    // =========================================================
    // PAYROLL REPORT
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/report")
    public List<Payroll> getPayrollReport(
            @RequestParam String month,
            @RequestParam Integer year) {

        return payrollService.getPayrollReport(
                month,
                year);
    }

    // =========================================================
    // PAYROLL STATISTICS
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/statistics")
    public PayrollReportDTO getPayrollStatistics(
            @RequestParam String month,
            @RequestParam Integer year) {

        return payrollService.getPayrollStatistics(
                month,
                year);
    }

    // =========================================================
    // EMPLOYEE SALARY HISTORY
    // =========================================================

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/salary-history/{employeeId}")
    public List<PayrollDTO> getEmployeeSalaryHistory(
            @PathVariable Long employeeId) {

        return payrollService.getEmployeeSalaryHistory(
                employeeId);
    }

    // =========================================================
    // EXPORT PAYROLL TO EXCEL
    // =========================================================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/export/excel")
    public ResponseEntity<InputStreamResource> exportPayrollToExcel(

            @RequestParam String month,
            @RequestParam Integer year)

            throws IOException {

        List<Payroll> payrollList =
                payrollService.getPayrollByMonthAndYear(
                        month,
                        year);

        ByteArrayInputStream in =
                PayrollExcelExporter.export(
                        payrollList);

        HttpHeaders headers =
                new HttpHeaders();

        headers.add(
                "Content-Disposition",
                "attachment; filename=Payroll_Report.xlsx");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(
                        MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        ))
                .body(
                        new InputStreamResource(in));
    }

    // =========================================================
    // EXPORT PAYROLL TO PDF
    // =========================================================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/export/pdf")
    public ResponseEntity<InputStreamResource> exportPayrollToPdf(

            @RequestParam String month,
            @RequestParam Integer year)

            throws DocumentException {

        List<Payroll> payrollList =
                payrollService.getPayrollByMonthAndYear(
                        month,
                        year);

        ByteArrayInputStream in =
                PayrollPdfExporter.export(
                        payrollList);

        HttpHeaders headers =
                new HttpHeaders();

        headers.add(
                "Content-Disposition",
                "attachment; filename=Payroll_Report.pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(
                        MediaType.APPLICATION_PDF)
                .body(
                        new InputStreamResource(in));
    }
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(
            RuntimeException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                    java.util.Map.of(
                        "message",
                        ex.getMessage()
                    )
                );
    }
    
    
}