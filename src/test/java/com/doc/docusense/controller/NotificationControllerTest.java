package com.doc.docusense.controller;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Notification;
import com.doc.docusense.commons.Signature;
import com.doc.docusense.commons.User;
import com.doc.docusense.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class NotificationControllerTest {

    private MockMvc mockMvc;
    @Mock
    private NotificationService notificationService;
    @InjectMocks
    private NotificationController control;

    @Autowired
    private ObjectMapper objectMapper;
    private Notification notification;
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

        notification = new Notification(user, "Please review document #2.", document, signature);
        notification.setId(1L);
        notification.setRead(false);

        mockMvc = MockMvcBuilders.standaloneSetup(control).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        //objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }


    @Test
    void testGetNotificationById_200() throws Exception {
        Long id = 1L;
        when(notificationService.getNotificationById(1L)).thenReturn(Optional.of(notification));

        mockMvc.perform(get("/api/notifications/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.message").value("Please review document #2."))
                .andExpect(jsonPath("$.isRead").value(false))
                .andExpect(jsonPath("$.recipient.email").value("test@example.com"))
                .andExpect(jsonPath("$.document.filename").value("test.pdf"))
                .andExpect(jsonPath("$.signature.id").value(1L));
    }

    @Test
    void testGetNotificationById_404() throws Exception {
        Long id = 99L;
        when(notificationService.getNotificationById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/notifications/{id}", id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Notification not found."));
    }

    @Test
    void testGetNotificationByUserId_200() throws Exception {
        Long userid = 1L;
        when(notificationService.getNotificationsByUserId(1L)).thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notifications/user/{userid}", userid)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].message").value("Please review document #2."))
                .andExpect(jsonPath("$[0].isRead").value(false))
                .andExpect(jsonPath("$[0].recipient.email").value("test@example.com"))
                .andExpect(jsonPath("$[0].document.filename").value("test.pdf"))
                .andExpect(jsonPath("$[0].signature.id").value(1L));
    }

    @Test
    void testGetNotificationByUserId_404() throws Exception {
        Long userid = 99L;
        when(notificationService.getNotificationsByUserId(99L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/notifications/user/{userid}", userid))
                .andExpect(status().isNotFound())
                .andExpect(content().string("No notifications found for user ID: " + userid));
    }

    @Test
    void testCreateNotification_201() throws Exception {
        when(notificationService.createNotification(ArgumentMatchers.any(Notification.class))).thenReturn(notification);

        mockMvc.perform(post("/api/notifications/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(notification)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.message").value("Please review document #2."))
                .andExpect(jsonPath("$.isRead").value(false))
                .andExpect(jsonPath("$.recipient.email").value("test@example.com"))
                .andExpect(jsonPath("$.document.filename").value("test.pdf"))
                .andExpect(jsonPath("$.signature.id").value(1L));
    }

    @Test
    void testCreateNotification_400() throws Exception {
        // Case 1: Recipient is null
        Notification notificationNoUser = new Notification();
        notificationNoUser.setRecipient(null);
        notificationNoUser.setMessage("No user");

        mockMvc.perform(post("/api/notifications/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(notificationNoUser)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Recipient and message are required."));

        // Case 2: Message is null
        Notification notificationNoMsg = new Notification();
        notificationNoMsg.setMessage(null);
        notificationNoMsg.setRecipient(user);

        mockMvc.perform(post("/api/notifications/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(notificationNoMsg)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Recipient and message are required."));

        // Case 3: Message is empty
        Notification notificationEmptyMsg = new Notification();
        notificationEmptyMsg.setMessage("");
        notificationEmptyMsg.setRecipient(user);

        mockMvc.perform(post("/api/notifications/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(notificationEmptyMsg)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Recipient and message are required."));
    }

    @Test
    void testCreateNotification_500() throws Exception {
        Notification validNotification = new Notification();
        validNotification.setMessage("Test message");
        validNotification.setRecipient(user);

        when(notificationService.createNotification(ArgumentMatchers.any(Notification.class)))
                .thenThrow(new RuntimeException("Database failure"));

        mockMvc.perform(post("/api/notifications/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validNotification)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Failed to create notification: Database failure")));
    }


    @Test
    void testDeleteNotification_200() throws Exception {
        Long id = 1L;
        when(notificationService.deleteNotification(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/notifications/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().string("Notification deleted."));
    }

    @Test
    void testDeleteNotification_404() throws Exception {
        Long id = 99L;
        when(notificationService.deleteNotification(99L)).thenReturn(false);

        mockMvc.perform(delete("/api/notifications/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Notification not found."));
    }

    @Test
    void testMarkAsRead_200() throws Exception {
        Long id = 1L;
        when(notificationService.markReadStatus(1L, true)).thenReturn(true);

        mockMvc.perform(put("/api/notifications/{id}/mark-read", id))
                .andExpect(status().isOk())
                .andExpect(content().string("Notification marked as read."));
    }

    @Test
    void testMarkAsRead_404() throws Exception {
        Long id = 99L;
        when(notificationService.markReadStatus(99L, true)).thenReturn(false);

        mockMvc.perform(put("/api/notifications/{id}/mark-read", id))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Notification not found."));
    }

    @Test
    void testMarkAsUnRead_200() throws Exception {
        when(notificationService.markReadStatus(1L, false)).thenReturn(false);

        mockMvc.perform(put("/api/notifications/1/mark-unread"))
                .andExpect(status().isOk())
                .andExpect(content().string("Notification marked as unread."));
    }

    @Test
    void testMarkAsUnRead_404() throws Exception {
        when(notificationService.markReadStatus(99L, false)).thenReturn(true);

        mockMvc.perform(put("/api/notifications/99/mark-unread"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Notification not found."));
    }
}
