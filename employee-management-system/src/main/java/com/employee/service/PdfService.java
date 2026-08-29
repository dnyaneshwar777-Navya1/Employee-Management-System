package com.employee.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;

import org.springframework.stereotype.Service;

import com.employee.entity.Payroll;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

@Service
public class PdfService {

    public File generateSalarySlip(Payroll payroll) throws Exception {

        String fileName = "SalarySlip_" +
                payroll.getEmployee().getId() + "_" +
                payroll.getMonth() + "_" +
                payroll.getYear() + ".pdf";

        File file = new File(fileName);

        Document document = new Document();

        PdfWriter.getInstance(document, new FileOutputStream(file));

        document.open();

        document.add(new Paragraph("Employee Management System"));
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Salary Slip"));
        document.add(new Paragraph("---------------------------"));

        document.add(new Paragraph("Employee : "
                + payroll.getEmployee().getFirstName()));

        document.add(new Paragraph("Month : "
                + payroll.getMonth()));

        document.add(new Paragraph("Year : "
                + payroll.getYear()));

        document.add(new Paragraph("Basic Salary : ₹"
                + payroll.getBasicSalary()));

        document.add(new Paragraph("Bonus : ₹"
                + payroll.getBonus()));

        document.add(new Paragraph("Deductions : ₹"
                + payroll.getDeductions()));

        document.add(new Paragraph("Net Salary : ₹"
                + payroll.getNetSalary()));

        document.close();

        return file;
    }
    
    public ByteArrayInputStream generateSalarySlipPdf(Payroll payroll)
            throws Exception {

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Document document = new Document();

        PdfWriter.getInstance(
                document,
                outputStream
        );

        document.open();

        document.add(
                new Paragraph("Employee Management System")
        );

        document.add(
                new Paragraph(" ")
        );

        document.add(
                new Paragraph("SALARY SLIP")
        );

        document.add(
                new Paragraph("---------------------------")
        );

        document.add(
                new Paragraph(
                        "Employee ID : "
                        + payroll.getEmployee().getId()
                )
        );

        document.add(
                new Paragraph(
                        "Employee : "
                        + payroll.getEmployee().getFirstName()
                        + " "
                        + payroll.getEmployee().getLastName()
                )
        );

        document.add(
                new Paragraph(
                        "Department : "
                        + payroll.getEmployee().getDepartment()
                )
        );

        document.add(
                new Paragraph(
                        "Month : "
                        + payroll.getMonth()
                )
        );

        document.add(
                new Paragraph(
                        "Year : "
                        + payroll.getYear()
                )
        );

        document.add(
                new Paragraph(
                        "Generated Date : "
                        + payroll.getGeneratedDate()
                )
        );

        document.add(
                new Paragraph(" ")
        );

        document.add(
                new Paragraph(
                        "Basic Salary : ₹"
                        + payroll.getBasicSalary()
                )
        );

        document.add(
                new Paragraph(
                        "Bonus : ₹"
                        + payroll.getBonus()
                )
        );

        document.add(
                new Paragraph(
                        "Deductions : ₹"
                        + payroll.getDeductions()
                )
        );

        document.add(
                new Paragraph(
                        "Net Salary : ₹"
                        + payroll.getNetSalary()
                )
        );

        document.close();

        return new ByteArrayInputStream(
                outputStream.toByteArray()
        );
    }
}