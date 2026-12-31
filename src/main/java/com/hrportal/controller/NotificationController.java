
package com.hrportal.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hrportal.dto.NotificationResponse;
import com.hrportal.service.NotificationService;

/**
 * REST controller for managing notifications of authenticated users.
 */
@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:5173")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Constructor injection for notification service.
     */
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Returns all notifications for the logged-in user.
     */
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(
            Authentication authentication) {

        String recipientEmail = authentication.getName();

        List<NotificationResponse> notifications =
                notificationService.getMyNotifications(recipientEmail, role(authentication));

        return ResponseEntity.ok(notifications);
    }

    /**
     * Returns unread notifications for the logged-in user.
     */
    @GetMapping("/unread")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(
            Authentication authentication) {

        String recipientEmail = authentication.getName();

        List<NotificationResponse> notifications =
                notificationService.getUnreadNotifications(recipientEmail, role(authentication));

        return ResponseEntity.ok(notifications);
    }

    /**
     * Returns the unread notification count.
     */
    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(
            Authentication authentication) {

        String recipientEmail = authentication.getName();

        long count = notificationService.getUnreadCount(recipientEmail, role(authentication));

        return ResponseEntity.ok(count);
    }

    /**
     * Marks a notification as read after verifying ownership.
     */
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication) {

        String recipientEmail = authentication.getName();

        NotificationResponse response =
                notificationService.markAsRead(notificationId, recipientEmail, role(authentication));

        return ResponseEntity.ok(response);
    }

    /**
     * Deletes a notification after verifying ownership.
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long notificationId,
            Authentication authentication) {

        String recipientEmail = authentication.getName();

        notificationService.deleteNotification(
                notificationId, recipientEmail, role(authentication));

        return ResponseEntity.noContent().build();
    }
    private String role(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_"))
                .findFirst().orElseThrow().substring(5);
    }
}

