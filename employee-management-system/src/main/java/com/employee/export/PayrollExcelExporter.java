package com.employee.export;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.employee.entity.Payroll;

public class PayrollExcelExporter {

    public static ByteArrayInputStream export(List<Payroll> payrollList)
            throws IOException {

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Payroll Report");

        // Header Row
        Row header = sheet.createRow(0);

        header.createCell(0).setCellValue("Employee ID");
        header.createCell(1).setCellValue("Employee Name");
        header.createCell(2).setCellValue("Month");
        header.createCell(3).setCellValue("Year");
        header.createCell(4).setCellValue("Basic Salary");
        header.createCell(5).setCellValue("Bonus");
        header.createCell(6).setCellValue("Deductions");
        header.createCell(7).setCellValue("Net Salary");

        int rowIndex = 1;

        for (Payroll payroll : payrollList) {

            Row row = sheet.createRow(rowIndex++);

            row.createCell(0).setCellValue(
                    payroll.getEmployee().getId());

            row.createCell(1).setCellValue(
                    payroll.getEmployee().getFirstName()
                    + " "
                    + payroll.getEmployee().getLastName());

            row.createCell(2).setCellValue(
                    payroll.getMonth());

            row.createCell(3).setCellValue(
                    payroll.getYear());

            row.createCell(4).setCellValue(
                    payroll.getBasicSalary());

            row.createCell(5).setCellValue(
                    payroll.getBonus());

            row.createCell(6).setCellValue(
                    payroll.getDeductions());

            row.createCell(7).setCellValue(
                    payroll.getNetSalary());
        }

        // Auto-size columns
        for (int i = 0; i < 8; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        workbook.write(out);

        workbook.close();

        return new ByteArrayInputStream(out.toByteArray());
    }
}