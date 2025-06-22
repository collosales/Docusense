package com.doc.docusense.service;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Notification;
import com.doc.docusense.commons.User;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.NotificationRepository;
import com.doc.docusense.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository,
                               DocumentRepository documentRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
    }

    /**
     * setter for emailservice
     */
    public void setEmailService(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Get all notifications for a specific user ID.
     * @param userId the ID of the user
     * @return list of notifications
     */
    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByRecipientId(userId);
    }

    /**
     * Retrieves a notification by its ID.
     * @param notificationId the ID of the notification to retrieve
     * @return an Optional containing the notification if found
     */
    public Optional<Notification> getNotificationById(Long notificationId) {
        return notificationRepository.findById(notificationId);
    }

    /**
     * Counts the number of unread notifications for a specific user.
     * @param userId the ID of the user whose unread notifications are to be counted
     * @return the count of unread notifications for the user
     */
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
     * Create a new notification and send it by email as well.
     * @param notification the notification to create
     * @return saved notification
     */
    public Notification createNotification(Notification notification) {

        // retrieve the whole user
        User recipient = userRepository.findById(notification.getRecipient().getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        notification.setRecipient(recipient);

        // retrieve the whole document
        if (notification.getDocument() != null) {
            DocumentMetadata document = documentRepository.findById(notification.getDocument().getId())
                    .orElseThrow(() -> new RuntimeException("Document not found"));
            notification.setDocument(document);
        }

        // set and save the other parameters
        notification.setRead(false);
        notification.setNotified_at(java.time.LocalDateTime.now());
        Notification newNotif = notificationRepository.save(notification);

        // send email
        String email = recipient.getEmail();
        String subject = "📩 New Notification from DocuSense";
        String body = "Hi " + recipient.getFirstName() + ",\n\n"
                + "You have a new notification:\n\n\"" + notification.getMessage() + "\"\n\n"
                + "Log into DocuSense to view it.";
        emailService.sendNotificationEmail(email, subject, body);

        return newNotif;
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
