package com.doc.docusense.service;

import com.doc.docusense.commons.Notification;
import com.doc.docusense.repos.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Autowired
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Get all notifications for a specific user ID.
     * @param userId the ID of the user
     * @return list of notifications
     */
    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByRecipientId(userId);
    }

    public Optional<Notification> getNotificationById(Long notificationId) {
        return notificationRepository.findById(notificationId);
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByRecipientIdAndIsReadFalse(userId);
    }


    /**
     * Mark a specific notification as read/unread.
     * @param notificationId ID of the notification
     * @param isRead status to be achieved
     * @return true if updated, false if not found
     */
    public boolean markReadStatus(Long notificationId, boolean isRead) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        if (notificationOpt.isPresent()) {
            Notification notification = notificationOpt.get();
            notification.setRead(isRead);
            notificationRepository.save(notification);
            return true;
        }
        return false;
    }

    /**
     * Create a new notification.
     * @param notification the notification to create
     * @return saved notification
     */
    public Notification createNotification(Notification notification) {
        notification.setRead(false);
        notification.setNotified_at(java.time.LocalDateTime.now());
        return notificationRepository.save(notification);
    }

    /**
     * Delete a notification by ID.
     * @param notificationId ID of the notification
     * @return true if deleted, false if not found
     */
    public boolean deleteNotification(Long notificationId) {
        if (notificationRepository.existsById(notificationId)) {
            notificationRepository.deleteById(notificationId);
            return true;
        }
        return false;
    }
}
