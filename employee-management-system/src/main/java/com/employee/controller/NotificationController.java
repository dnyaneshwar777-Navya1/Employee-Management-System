
package com.employee.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.employee.dto.NotificationDTO;
import com.employee.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    // =====================================================
    // GET ALL MY NOTIFICATIONS
    // =====================================================

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<NotificationDTO>> getMyNotifications(
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                notificationService.getMyNotifications(username)
        );
    }

    // =====================================================
    // GET UNREAD NOTIFICATIONS
    // =====================================================

    @GetMapping("/unread")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<NotificationDTO>> getUnreadNotifications(
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(username)
        );
    }

    // =====================================================
    // GET UNREAD COUNT
    // =====================================================

    @GetMapping("/unread-count")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Long> getUnreadCount(
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                notificationService.getUnreadCount(username)
        );
    }

    // =====================================================
    // MARK NOTIFICATION AS READ
    // =====================================================

    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<NotificationDTO> markAsRead(
            @PathVariable Long id,
            Authentication authentication) {

        String username = authentication.getName();

        return ResponseEntity.ok(
                notificationService.markAsRead(id, username)
        );
    }

    // =====================================================
    // MARK ALL AS READ
    // =====================================================

    @PutMapping("/read-all")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<String> markAllAsRead(
            Authentication authentication) {

        String username = authentication.getName();

        notificationService.markAllAsRead(username);

        return ResponseEntity.ok(
                "All notifications marked as read."
        );
    }

    // =====================================================
    // DELETE NOTIFICATION
    // =====================================================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<String> deleteNotification(
            @PathVariable Long id,
            Authentication authentication) {

        String username = authentication.getName();

        notificationService.deleteNotification(id, username);

        return ResponseEntity.ok(
                "Notification deleted successfully."
        );
    }

    // =====================================================
    // DELETE ALL NOTIFICATIONS
    // =====================================================

    @DeleteMapping("/delete-all")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<String> deleteAllNotifications(
            Authentication authentication) {

        String username = authentication.getName();

        notificationService.deleteAllNotifications(username);

        return ResponseEntity.ok(
                "All notifications deleted successfully."
        );
    }

    // =====================================================
    // ADMIN CREATE NOTIFICATION
    // =====================================================

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationDTO> createNotification(
            @RequestBody NotificationDTO notificationDTO) {

        return ResponseEntity.ok(
                notificationService.createNotification(
                        notificationDTO.getEmployeeId(),
                        notificationDTO.getTitle(),
                        notificationDTO.getMessage(),
                        notificationDTO.getType()
                )
        );
    }
}

