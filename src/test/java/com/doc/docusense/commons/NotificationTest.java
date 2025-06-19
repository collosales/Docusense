package com.doc.docusense.commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    private Notification notification;
    private User user;
    private DocumentMetadata document;
    private Signature signature;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        document = new DocumentMetadata();
        document.setId(2L);
        document.setFilename("test.pdf");

        signature = new Signature();
        signature.setId(3L);
        signature.setSigned(true);

        // using the custom constructor
        notification = new Notification(user, "Please review document #2.", document, signature);
        notification.setId(4L);
    }

    @Test
    void testConstructorInitialization() {
        assertEquals(4L, notification.getId());
        assertEquals(user, notification.getRecipient());
        assertEquals("Please review document #2.", notification.getMessage());
        assertEquals(document, notification.getDocument());
        assertEquals(signature, notification.getSignature());
        assertFalse(notification.getisRead());
        assertNotNull(notification.getNotified_at());
    }

    @Test
    void testNoOrAllArgsConstructor() {
        Notification emptyNotification = new Notification();
        emptyNotification.setId(10L);
        assertEquals(10L, emptyNotification.getId());

        Notification fullNotification = new Notification(11L, user, "full", false,
                LocalDateTime.of(2024, 6, 4, 14, 30), document, signature);
        assertEquals(11L, fullNotification.getId());
    }

    @Test
    void testEqualsAndHashCode() {
        Notification sameIdNotification = new Notification(user, "Please sign!", document, signature);
        sameIdNotification.setId(4L);

        Notification differentIdNotification = new Notification(user, "Don't sign?", document, signature);
        differentIdNotification.setId(5L);

        assertNotEquals(notification, 3);
        assertEquals(notification, notification);
        assertEquals(notification, sameIdNotification);
        assertNotEquals(notification, differentIdNotification);
        assertEquals(notification.hashCode(), sameIdNotification.hashCode());
    }

    @Test
    void testReadStatus() {
        assertFalse(notification.getisRead());
        notification.setRead(true);
        assertTrue(notification.getisRead());
    }

    @Test
    void testToStringIsNotNull() {
        assertNotNull(notification.toString());
    }

    @Test
    public void testToStringNull() {
        Notification n = new Notification();
        n.setId(1L);
        n.setMessage("Hello");
        n.setRead(true);
        n.setNotified_at(LocalDateTime.of(2024, 1, 1, 10, 0));
        n.setRecipient(null);
        n.setDocument(null);
        n.setSignature(null);

        String expected = "Notification{" +
                "id=1" +
                ", recipient=null" +
                ", message='Hello'" +
                ", isRead=true" +
                ", notified_at=2024-01-01T10:00" +
                ", documentId='none" +
                ", signatureId='none" +
                '}';

        assertEquals(expected, n.toString());
    }
}
