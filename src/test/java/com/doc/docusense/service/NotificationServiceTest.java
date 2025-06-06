package com.doc.docusense.service;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Notification;
import com.doc.docusense.commons.Signature;
import com.doc.docusense.commons.User;
import com.doc.docusense.repos.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @InjectMocks
    private NotificationService notificationService;

    @Mock
    private NotificationRepository notificationRepository;

    private Notification notification;
    private Notification notification2;
    private DocumentMetadata document;
    private Signature signature;
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        document = new DocumentMetadata();
        document.setId(1L);
        document.setFilename("test.pdf");

        signature = new Signature();
        signature.setId(1L);
        signature.setSigned(true);

        notification = new Notification(user, "Please review document #1.", document, signature);
        notification.setId(1L);
        notification.setRead(false);

        notification2 = new Notification(user, "Please review document #2.", document, signature);
        notification2.setId(2L);
        notification2.setRead(true);
    }

    @Test
    void testGetByUserId_200() {

        Long userId = 1L;
        when(notificationRepository.findByRecipientId(1L)) .thenReturn(Arrays.asList(notification, notification2));
        List<Notification> result = notificationService.getNotificationsByUserId(userId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(notification, result.get(0));
        assertEquals(notification2, result.get(1));
        verify(notificationRepository, times(1)).findByRecipientId(userId);
    }

    @Test
    void testGetByUserId_404() {

        Long userId = 2L;
        when(notificationRepository.findByRecipientId(userId)).thenReturn(List.of());
        List<Notification> result = notificationService.getNotificationsByUserId(userId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(notificationRepository, times(1)).findByRecipientId(userId);
    }

    @Test
    void testGetByUserId_500() {

        Long userId = 1L;
        when(notificationRepository.findByRecipientId(userId))
                .thenThrow(new RuntimeException("Database failure!"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            notificationService.getNotificationsByUserId(userId);
        });

        assertEquals("Database failure!", exception.getMessage());
        verify(notificationRepository, times(1)).findByRecipientId(userId);
    }


    @Test
    void testGetById_200() {

        Long notifId = 1L;
        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notification));
        Optional<Notification> result = notificationService.getNotificationById(notifId);

        assertTrue(result.isPresent());
        assertEquals(notification, result.get());
        verify(notificationRepository, times(1)).findById(notifId);
    }

    @Test
    void testGetById_404() {
        Long notifId = 999L;
        when(notificationRepository.findById(notifId)).thenReturn(Optional.empty());
        Optional<Notification> result = notificationService.getNotificationById(notifId);

        assertTrue(result.isEmpty());
        verify(notificationRepository, times(1)).findById(notifId);
    }

    @Test
    void testGetById_500() {
        Long notifId = 1L;
        when(notificationRepository.findById(notifId))
                .thenThrow(new RuntimeException("Database failure!"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            notificationService.getNotificationById(notifId);
        });

        assertEquals("Database failure!", exception.getMessage());
            verify(notificationRepository, times(1)).findById(notifId);
    }

    @Test
    void testMarkReadStatus_200() {
        Long notifId = 1L;
        notification.setRead(false); // initially unread
        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notification));
        boolean result = notificationService.markReadStatus(notifId, true); // mark as read

        assertTrue(result);
        assertTrue(notification.getisRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    void testMarkUnReadStatus_200() {
        Long notifId = 1L;
        notification.setRead(true); // initially read
        when(notificationRepository.findById(notifId)).thenReturn(Optional.of(notification));
        boolean result = notificationService.markReadStatus(notifId, false); // mark as unread

        assertTrue(result);
        assertFalse(notification.getisRead());
        verify(notificationRepository).save(notification);
    }


    @Test
    void testMarkReadStatus_404() {
        Long notifId = 999L;
        when(notificationRepository.findById(notifId)).thenReturn(Optional.empty());
        boolean result = notificationService.markReadStatus(notifId, true);

        assertFalse(result);
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void testCreateNotification_200() {
        Notification inputNotification = new Notification(user, "New document available", document, signature);
        inputNotification.setId(null); // not yet persisted
        Notification savedNotification = new Notification(user, "New document available", document, signature);
        savedNotification.setId(10L); // simulate DB assigning ID
        when(notificationRepository.save(any(Notification.class))).thenReturn(savedNotification);

        Notification result = notificationService.createNotification(inputNotification);

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertFalse(result.getisRead());
        assertEquals("New document available", result.getMessage());
        assertNotNull(result.getNotified_at());
        verify(notificationRepository).save(inputNotification);
    }

    @Test
    void testDeleteNotification_200() {
        Long notifId = 1L;
        when(notificationRepository.existsById(notifId)).thenReturn(true);
        doNothing().when(notificationRepository).deleteById(notifId);
        boolean result = notificationService.deleteNotification(notifId);

        assertTrue(result);
        verify(notificationRepository).existsById(notifId);
        verify(notificationRepository).deleteById(notifId);
    }

    @Test
    void testDeleteNotification_404() {
        Long notifId = 999L;
        when(notificationRepository.existsById(notifId)).thenReturn(false);
        boolean result = notificationService.deleteNotification(notifId);

        assertFalse(result);
        verify(notificationRepository).existsById(notifId);
        verify(notificationRepository, never()).deleteById(any());
    }
}
