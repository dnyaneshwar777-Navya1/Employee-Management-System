package com.employee.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.employee.service.EmailService;
import jakarta.mail.MessagingException;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping("/send")
    public String sendEmail(@RequestParam String to) {

        emailService.sendEmail(
                to,
                "Spring Boot Email Test",
                "Congratulations! Your Spring Boot Email configuration is working successfully.");

        return "Email sent successfully!";
    }
    
    @GetMapping("/send-html")
    public String sendHtmlEmail(
            @RequestParam String to,
            @RequestParam String name)
            throws MessagingException {

        emailService.sendHtmlEmail(
                to,
                "Welcome to Employee Management System",
                name);

        return "HTML Email sent successfully!";
    }
}
