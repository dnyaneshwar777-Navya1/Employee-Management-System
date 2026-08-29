
package com.employee.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.employee.dto.NotificationDTO;
import com.employee.entity.Employee;
import com.employee.entity.Notification;
import com.employee.entity.User;
import com.employee.exception.EmployeeNotFoundException;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.NotificationRepository;
import com.employee.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            EmployeeRepository employeeRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    // =====================================================
    // GET CURRENT EMPLOYEE
    // =====================================================

    private Employee getEmployeeByUsername(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found with username : " + username));

        return employeeRepository.findByEmail(user.getEmail())
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with email : "
                                        + user.getEmail()));
    }

    // =====================================================
    // GET ALL MY NOTIFICATIONS
    // =====================================================

    public List<NotificationDTO> getMyNotifications(String username) {

        Employee employee = getEmployeeByUsername(username);

        return notificationRepository
                .findByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // =====================================================
    // GET UNREAD NOTIFICATIONS
    // =====================================================

    public List<NotificationDTO> getUnreadNotifications(String username) {

        Employee employee = getEmployeeByUsername(username);

        return notificationRepository
                .findByEmployeeIdAndReadFalseOrderByCreatedAtDesc(
                        employee.getId())
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // =====================================================
    // GET UNREAD COUNT
    // =====================================================

    public long getUnreadCount(String username) {

        Employee employee = getEmployeeByUsername(username);

        return notificationRepository
                .countByEmployeeIdAndReadFalse(employee.getId());
    }

    // =====================================================
    // MARK ONE NOTIFICATION AS READ
    // =====================================================

    @Transactional
    public NotificationDTO markAsRead(
            Long notificationId,
            String username) {

        Employee employee = getEmployeeByUsername(username);

        Notification notification =
                notificationRepository.findById(notificationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Notification not found with id : "
                                                + notificationId));

        // Security check
        if (!notification.getEmployee().getId()
                .equals(employee.getId())) {

            throw new RuntimeException(
                    "You are not allowed to access this notification.");
        }

        notification.setRead(true);

        Notification savedNotification =
                notificationRepository.save(notification);

        return convertToDTO(savedNotification);
    }

    // =====================================================
    // MARK ALL NOTIFICATIONS AS READ
    // =====================================================

    @Transactional
    public void markAllAsRead(String username) {

        Employee employee = getEmployeeByUsername(username);

        List<Notification> notifications =
                notificationRepository
                        .findByEmployeeIdAndReadFalseOrderByCreatedAtDesc(
                                employee.getId());

        for (Notification notification : notifications) {
            notification.setRead(true);
        }

        notificationRepository.saveAll(notifications);
    }

    // =====================================================
    // DELETE NOTIFICATION
    // =====================================================

    @Transactional
    public void deleteNotification(
            Long notificationId,
            String username) {

        Employee employee = getEmployeeByUsername(username);

        Notification notification =
                notificationRepository.findById(notificationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Notification not found with id : "
                                                + notificationId));

        // Security check
        if (!notification.getEmployee().getId()
                .equals(employee.getId())) {

            throw new RuntimeException(
                    "You are not allowed to delete this notification.");
        }

        notificationRepository.delete(notification);
    }

    // =====================================================
    // DELETE ALL MY NOTIFICATIONS
    // =====================================================

    @Transactional
    public void deleteAllNotifications(String username) {

        Employee employee = getEmployeeByUsername(username);

        List<Notification> notifications =
                notificationRepository
                        .findByEmployeeIdOrderByCreatedAtDesc(
                                employee.getId());

        notificationRepository.deleteAll(notifications);
    }

    // =====================================================
    // CREATE NOTIFICATION - ADMIN
    // =====================================================

    @Transactional
    public NotificationDTO createNotification(
            Long employeeId,
            String title,
            String message,
            String type) {

        // Validate employeeId
        if (employeeId == null) {
            throw new IllegalArgumentException(
                    "employeeId is required");
        }

        // Validate title
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "title is required");
        }

        // Validate message
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "message is required");
        }

        // Validate type
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                    "type is required");
        }

        // Find employee
        Employee employee =
                employeeRepository.findById(employeeId)
                        .orElseThrow(() ->
                                new EmployeeNotFoundException(
                                        "Employee not found with id : "
                                                + employeeId));

        // Create notification
        Notification notification = new Notification();

        notification.setEmployee(employee);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        // Save
        Notification savedNotification =
                notificationRepository.save(notification);

        // Convert to DTO
        return convertToDTO(savedNotification);
    }

    // =====================================================
    // CONVERT ENTITY TO DTO
    // =====================================================

    private NotificationDTO convertToDTO(
            Notification notification) {

        NotificationDTO dto = new NotificationDTO();

        dto.setId(notification.getId());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setRead(notification.isRead());
        dto.setCreatedAt(notification.getCreatedAt());

        if (notification.getEmployee() != null) {

            dto.setEmployeeId(
                    notification.getEmployee().getId());
        }

        return dto;
    }
}

