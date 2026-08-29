package com.employee.aspect;

import java.time.LocalDateTime;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.employee.annotation.AuditAction;
import com.employee.entity.AuditLog;
import com.employee.service.AuditLogService;

@Aspect
@Component
public class AuditLogAspect {

    private final AuditLogService auditLogService;

    public AuditLogAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @AfterReturning("@annotation(auditAction)")
    public void logAudit(JoinPoint joinPoint,
                         AuditAction auditAction) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = "Anonymous";

        if (authentication != null &&
                authentication.isAuthenticated()) {

            username = authentication.getName();
        }

        AuditLog log = new AuditLog();

        log.setUsername(username);
        log.setAction(auditAction.action());
        log.setModule(auditAction.module());
        log.setDescription(
                joinPoint.getSignature().getName()
                        + " executed successfully");
        log.setCreatedAt(LocalDateTime.now());

        // Capture Entity ID
        Object[] args = joinPoint.getArgs();

        for (Object arg : args) {

            if (arg instanceof Long) {
                log.setEntityId((Long) arg);
                break;
            }
        }

        auditLogService.save(log);
    }
}