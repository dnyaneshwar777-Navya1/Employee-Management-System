package com.employee.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import org.springframework.stereotype.Service;

import com.employee.entity.Employee;
import com.employee.repository.EmployeeRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class EmployeePdfService {

    private final EmployeeRepository employeeRepository;

    public EmployeePdfService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public ByteArrayInputStream generateEmployeePdf() throws Exception {

        List<Employee> employees = employeeRepository.findAll();

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter.getInstance(document, out);

        document.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);

        document.add(new Paragraph("Employee Report", titleFont));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);

        table.addCell(new PdfPCell(new Phrase("ID")));
        table.addCell(new PdfPCell(new Phrase("First Name")));
        table.addCell(new PdfPCell(new Phrase("Last Name")));
        table.addCell(new PdfPCell(new Phrase("Email")));
        table.addCell(new PdfPCell(new Phrase("Department")));
        table.addCell(new PdfPCell(new Phrase("Salary")));

        for (Employee employee : employees) {

            table.addCell(String.valueOf(employee.getId()));
            table.addCell(employee.getFirstName());
            table.addCell(employee.getLastName());
            table.addCell(employee.getEmail());
            table.addCell(employee.getDepartment());
            table.addCell(String.valueOf(employee.getSalary()));
        }

        document.add(table);

        document.close();

        return new ByteArrayInputStream(out.toByteArray());
    }
}
