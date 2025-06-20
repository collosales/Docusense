package com.doc.docusense.controller;

import com.doc.docusense.commons.Notification;
import com.doc.docusense.commons.User;
import com.doc.docusense.service.NotificationService;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    @Autowired
    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    /**
     * Get all notifications for a user by user ID.
     * @param userId the ID of the user
     * @return list of notifications
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNotificationsByUserId(@PathVariable Long userId) {
        List<Notification> notifications = notificationService.getNotificationsByUserId(userId);
        if (notifications.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No notifications found for user ID: " + userId);
        }
        return ResponseEntity.ok(notifications);
    }


    /**
     * Get the notification with the specified id.
     * @param id of the notification you want to retrieve
     * @return desired notification
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getNotificationById(@PathVariable Long id) {
        Optional<Notification> notificationOpt = notificationService.getNotificationById(id);
        if (notificationOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Notification not found.");
        }
        return ResponseEntity.ok(notificationOpt.get());
    }


    /**
     * Mark a specific notification as read by its ID
     * @param notificationId ID of the notification
     * @return status message
     */
    @PutMapping("/{notificationId}/mark-read")
    public ResponseEntity<String> markAsRead(@PathVariable Long notificationId) {
        boolean updated = notificationService.markReadStatus(notificationId, true);
        if (updated) {
            return ResponseEntity.ok("Notification marked as read.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Notification not found.");
        }
    }


    /**
     * Mark a specific notification as unread by its ID
     * @param notificationId ID of the notification
     * @return status message
     */
    @PutMapping("/{notificationId}/mark-unread")
    public ResponseEntity<String> markAsUnread(@PathVariable Long notificationId) {
        boolean updated = notificationService.markReadStatus(notificationId, false);
        if (updated) {
            return ResponseEntity.ok("Notification marked as unread.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Notification not found.");
        }
    }


    /**
     * Create a new notification - system can use this OR admins
     * @param notification Notification object to save
     * @return saved notification
     */
    @PostMapping("/create")
    public ResponseEntity<?> createNotification(@RequestBody Notification notification, HttpServletRequest request) {
        try {
            // get user from JWT
            String token = JwtTokenUtil.extractToken(request);
            String email = JwtTokenUtil.extractEmail(token);

            Optional<User> optionalUser = userService.findByEmail(email);
            if (optionalUser.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized: User not found.");
            }

            // admin check
            User currentUser = optionalUser.get();
            if (!currentUser.isAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Admins only.");
            }

            // basic input check
            if (notification.getRecipient() == null || notification.getMessage() == null || notification.getMessage().isEmpty()) {
                return ResponseEntity.badRequest().body("Recipient and message are required.");
            }

            Notification savedNotification = notificationService.createNotification(notification);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedNotification);

       } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to create notification: " + e.getMessage());
        }
    }


    /**
     * Delete a notification by ID
     * @param id notification ID
     * @return status message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNotification(@PathVariable Long id) {
        boolean deleted = notificationService.deleteNotification(id);
        if (deleted) {
            return ResponseEntity.ok("Notification deleted.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Notification not found.");
        }
    }
}
