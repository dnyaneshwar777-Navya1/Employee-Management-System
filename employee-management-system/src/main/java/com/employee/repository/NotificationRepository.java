
package com.employee.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.employee.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByEmployeeIdOrderByCreatedAtDesc(
            Long employeeId);

    List<Notification> findByEmployeeIdAndReadFalseOrderByCreatedAtDesc(
            Long employeeId);

    long countByEmployeeIdAndReadFalse(
            Long employeeId);
}

