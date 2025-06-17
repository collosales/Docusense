package com.doc.docusense.service;

import com.doc.docusense.commons.Notification;
import com.doc.docusense.repos.NotificationRepository;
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
        Notification notification = new Notification();
        notificationService.createNotification(notification);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        Notification notification1 = captor.getValue();
        assertFalse(notification1.getisRead());
        assertNotNull(notification1.getNotified_at());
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