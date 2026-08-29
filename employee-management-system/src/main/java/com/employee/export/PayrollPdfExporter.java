package com.employee.export;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import com.employee.entity.Payroll;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

public class PayrollPdfExporter {

    public static ByteArrayInputStream export(List<Payroll> payrollList)
            throws DocumentException {

        Document document = new Document();

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);

        document.open();

        document.add(new Paragraph("Employee Payroll Report"));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(8);

        table.addCell("Employee ID");
        table.addCell("Employee Name");
        table.addCell("Month");
        table.addCell("Year");
        table.addCell("Basic Salary");
        table.addCell("Bonus");
        table.addCell("Deductions");
        table.addCell("Net Salary");

        for (Payroll payroll : payrollList) {

            table.addCell(String.valueOf(
                    payroll.getEmployee().getId()));

            table.addCell(
                    payroll.getEmployee().getFirstName()
                    + " "
                    + payroll.getEmployee().getLastName());

            table.addCell(payroll.getMonth());

            table.addCell(String.valueOf(
                    payroll.getYear()));

            table.addCell(String.valueOf(
                    payroll.getBasicSalary()));

            table.addCell(String.valueOf(
                    payroll.getBonus()));

            table.addCell(String.valueOf(
                    payroll.getDeductions()));

            table.addCell(String.valueOf(
                    payroll.getNetSalary()));
        }

        document.add(table);

        document.close();

        return new ByteArrayInputStream(out.toByteArray());
    }
}