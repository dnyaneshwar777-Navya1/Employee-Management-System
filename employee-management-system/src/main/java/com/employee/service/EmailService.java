package com.employee.service;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
     
    @Async("emailExecutor")
    public void sendEmail(String to,
                          String subject,
                          String body) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
    
    @Async("emailExecutor")
    public void sendHtmlEmail(String to,
            String subject,
            String employeeName)
throws MessagingException {

MimeMessage message = mailSender.createMimeMessage();

MimeMessageHelper helper =
new MimeMessageHelper(message, true);

helper.setTo(to);
helper.setSubject(subject);

String html = """
<html>
<body style="font-family: Arial, sans-serif;">
  <h2 style="color:blue;">
      Employee Management System
  </h2>

  <p>Dear <b>%s</b>,</p>

  <p>
      Welcome to our Employee Management System.
  </p>

  <p>
      Your account has been created successfully.
  </p>

  <br>

  <p>
      Regards,<br>
      HR Team
  </p>

</body>
</html>
""".formatted(employeeName);

helper.setText(html, true);

mailSender.send(message);
}
    
    @Async("emailExecutor")
    public void sendLeaveStatusEmail(String to,
            String employeeName,
            String leaveStatus)
throws MessagingException {

MimeMessage message = mailSender.createMimeMessage();

MimeMessageHelper helper = new MimeMessageHelper(message, true);

helper.setTo(to);

helper.setSubject("Leave Request " + leaveStatus);

String html = """
<html>
<body style="font-family: Arial, sans-serif;">

<h2 style="color:#0d6efd;">
Employee Management System
</h2>

<p>Dear <b>%s</b>,</p>

<p>Your leave request has been
<b>%s</b>.</p>

<p>Thank you.</p>

<br>

<p>
Regards,<br>
HR Team
</p>

</body>
</html>
""".formatted(employeeName, leaveStatus);

helper.setText(html, true);

mailSender.send(message);
}
    @Async("emailExecutor")
    public void sendPayrollGeneratedEmail(
            String to,
            String employeeName,
            String month,
            Integer year,
            Double netSalary)
            throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(to);

        helper.setSubject("Payroll Generated - " + month + " " + year);

        String html = """
            <html>
            <body style="font-family:Arial,sans-serif;">

            <h2 style="color:green;">
                Employee Management System
            </h2>

            <p>Dear <b>%s</b>,</p>

            <p>Your payroll has been generated successfully.</p>

            <table border="1" cellpadding="8" cellspacing="0">

                <tr>
                    <th>Month</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Year</th>
                    <td>%d</td>
                </tr>

                <tr>
                    <th>Net Salary</th>
                    <td>₹ %.2f</td>
                </tr>

            </table>

            <br>

            <p>
                Regards,<br>
                HR Team
            </p>

            </body>
            </html>
            """
            .formatted(
                    employeeName,
                    month,
                    year,
                    netSalary);

        helper.setText(html, true);

        mailSender.send(message);
    }
    
    @Async("emailExecutor")
    public void sendPayrollWithAttachment(
            String to,
            String employeeName,
            File pdfFile)
            throws Exception {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(to);

        helper.setSubject("Salary Slip");

        String html = """
                <html>
                <body>

                <h2>Employee Management System</h2>

                <p>Dear <b>%s</b>,</p>

                <p>
                Please find your salary slip attached.
                </p>

                <p>
                Regards,<br>
                HR Team
                </p>

                </body>
                </html>
                """.formatted(employeeName);

        helper.setText(html, true);

        helper.addAttachment(
                pdfFile.getName(),
                new FileSystemResource(pdfFile));

        mailSender.send(message);
    }
    
    @Async("emailExecutor")
    public void sendPasswordResetEmail(
            String to,
            String resetLink)
            throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(to);

        helper.setSubject("Reset Your Password");

        String html = """
            <html>
            <body style="font-family:Arial,sans-serif;">

            <h2 style="color:#0d6efd;">
            Employee Management System
            </h2>

            <p>Hello,</p>

            <p>
            We received a request to reset your password.
            </p>

            <p>
            Click the button below to reset your password.
            </p>

            <p>
            <a href="%s"
               style="
               background:#0d6efd;
               color:white;
               padding:12px 20px;
               text-decoration:none;
               border-radius:5px;">
               Reset Password
            </a>
            </p>

            <p>
            This link will expire in <b>15 minutes</b>.
            </p>

            <p>
            If you did not request this, simply ignore this email.
            </p>

            <br>

            Regards,<br>
            HR Team

            </body>
            </html>
            """.formatted(resetLink);

        helper.setText(html, true);

        mailSender.send(message);
    }
    
    
    @Async("emailExecutor")
    public void sendRegistrationEmail(
            String to,
            String username,
            String role)
            throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(to);

        helper.setSubject("Registration Successful - Employee Management System");

        String html = """
            <html>
            <body style="font-family:Arial,sans-serif;">

            <h2 style="color:#0d6efd;">
                Employee Management System
            </h2>

            <p>Dear <b>%s</b>,</p>

            <p>
                Your account has been registered successfully.
            </p>

            <table border="1"
                   cellpadding="8"
                   cellspacing="0"
                   style="border-collapse:collapse;">

                <tr>
                    <th>Username</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Role</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Status</th>
                    <td>Active</td>
                </tr>

            </table>

            <br>

            <p>
                You can now log in to the Employee Management System.
            </p>

            <p>
                Regards,<br>
                <b>HR Team</b>
            </p>

            </body>
            </html>
            """.formatted(username, username, role);

        helper.setText(html, true);

        mailSender.send(message);
    }
    
    @Async("emailExecutor")
    public void sendAttendanceEmail(
            String to,
            String employeeName,
            LocalDate attendanceDate,
            String status,
            LocalTime checkInTime,
            LocalTime checkOutTime,
            Double workingHours)
            throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(to);

        helper.setSubject(
                "Attendance Notification - " + attendanceDate);

        String checkIn = checkInTime != null
                ? checkInTime.toString()
                : "Not Available";

        String checkOut = checkOutTime != null
                ? checkOutTime.toString()
                : "Not Available";

        String hours = workingHours != null
                ? String.format("%.2f hours", workingHours)
                : "Not Available";

        String html = """
            <html>
            <body style="font-family:Arial,sans-serif;">

            <h2 style="color:#0d6efd;">
                Employee Management System
            </h2>

            <p>Dear <b>%s</b>,</p>

            <p>
                Your attendance has been updated successfully.
            </p>

            <table border="1"
                   cellpadding="8"
                   cellspacing="0"
                   style="border-collapse:collapse;">

                <tr>
                    <th>Attendance Date</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Status</th>
                    <td><b>%s</b></td>
                </tr>

                <tr>
                    <th>Check-In Time</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Check-Out Time</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Working Hours</th>
                    <td>%s</td>
                </tr>

            </table>

            <br>

            <p>
                Please keep this email for your records.
            </p>

            <p>
                Regards,<br>
                <b>HR Team</b>
            </p>

            </body>
            </html>
            """.formatted(
                    employeeName,
                    attendanceDate,
                    status,
                    checkIn,
                    checkOut,
                    hours);

        helper.setText(html, true);

        mailSender.send(message);
    }
    
    
    @Async("emailExecutor")
    public void sendLeaveAppliedEmail(
            String to,
            String employeeName,
            String leaveType,
            java.time.LocalDate startDate,
            java.time.LocalDate endDate,
            Integer totalDays,
            String reason)
            throws MessagingException {

        MimeMessage message = mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(to);

        helper.setSubject("Leave Application Submitted");

        String html = """
            <html>
            <body style="font-family:Arial,sans-serif;">

            <h2 style="color:#0d6efd;">
                Employee Management System
            </h2>

            <p>Dear <b>%s</b>,</p>

            <p>
                Your leave application has been submitted successfully.
            </p>

            <table border="1"
                   cellpadding="8"
                   cellspacing="0"
                   style="border-collapse:collapse;">

                <tr>
                    <th>Leave Type</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Start Date</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>End Date</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Total Days</th>
                    <td>%d</td>
                </tr>

                <tr>
                    <th>Reason</th>
                    <td>%s</td>
                </tr>

                <tr>
                    <th>Status</th>
                    <td style="color:#f0ad4e;">
                        PENDING
                    </td>
                </tr>

            </table>

            <br>

            <p>
                Your leave request is currently
                <b>PENDING</b> and is waiting for approval.
            </p>

            <p>
                Regards,<br>
                HR Team
            </p>

            </body>
            </html>
            """
            .formatted(
                    employeeName,
                    leaveType,
                    startDate,
                    endDate,
                    totalDays,
                    reason
            );

        helper.setText(html, true);

        mailSender.send(message);
    }
}