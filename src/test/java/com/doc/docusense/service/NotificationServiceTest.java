package com.doc.docusense.service;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Notification;
import com.doc.docusense.commons.User;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.NotificationRepository;
import com.doc.docusense.repos.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @InjectMocks
    private NotificationService notificationService;
    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(notificationRepository, userRepository,
                documentRepository);
        notificationService.setEmailService(emailService);
    }



    @Test
    void getNotificationsByUserId() {
        when(notificationRepository.findByRecipientId(1L)).thenReturn(List.of(new Notification()));
        assertEquals(List.of(new Notification()), notificationService.getNotificationsByUserId(1L));
    }

    @Test
    void getNotificationById() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(new Notification()));
        assertEquals(Optional.of(new Notification()), notificationService.getNotificationById(1L));
    }

    @Test
    void markReadStatus() {
        Notification notification = new Notification();
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notification));
        assertTrue(notificationService.markReadStatus(1L, true));
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification notification1 = captor.getValue();
        assertTrue(notification1.getisRead());
    }

    @Test
    void markReadStatus2() {
        assertFalse(notificationService.markReadStatus(1L, true));
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void createNotification() {
        User recipient = new User();
        recipient.setId(1L);
        recipient.setEmail("user@example.com");
        recipient.setFirstName("John");

        DocumentMetadata document = new DocumentMetadata();
        document.setId(2L);
        document.setFilename("file.pdf");

        Notification input = new Notification();
        input.setRecipient(recipient);
        input.setMessage("Test notification");
        input.setDocument(document); // optional

        when(userRepository.findById(1L)).thenReturn(Optional.of(recipient));
        when(documentRepository.findById(2L)).thenReturn(Optional.of(document));

        notificationService.createNotification(input);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertFalse(saved.getisRead());
        assertNotNull(saved.getNotified_at());
        assertEquals("Test notification", saved.getMessage());
        assertEquals(recipient, saved.getRecipient());
        assertEquals(document, saved.getDocument());

        verify(emailService).sendNotificationEmail(
                eq("user@example.com"),
                contains("New Notification"),
                contains("Test notification")
        );
    }


    @Test
    void deleteNotification() {
        when(notificationRepository.existsById(1L)).thenReturn(true);
        assertTrue(notificationService.deleteNotification(1L));
        verify(notificationRepository).deleteById(1L);
    }

    @Test
    void deleteNotification2() {
        assertFalse(notificationService.deleteNotification(1L));
        verify(notificationRepository, never()).deleteById(1L);
    }
}