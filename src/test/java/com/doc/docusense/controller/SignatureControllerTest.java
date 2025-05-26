package com.doc.docusense.controller;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.UserService;
import com.doc.docusense.workflow.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(SignatureController.class)
@ActiveProfiles("test")
class SignatureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Workflow workflow;

    @Autowired
    private UserService userService;

    @Autowired
    private DocumentFacade facade;

    private Optional<DocumentMetadata> optional;
    private DocumentMetadata docu;

    @TestConfiguration
    @Profile("test")
    static class TestConfig {

        @Bean
        @Primary
        public Workflow workflow() {
            return Mockito.mock(Workflow.class);
        }

        @Bean("userService")
        @Primary
        public UserService userService() {
            return Mockito.mock(UserService.class);
        }

        @Bean
        @Primary
        public DocumentFacade documentFacade() {
            return Mockito.mock(DocumentFacade.class);
        }
    }

    @BeforeEach
    void setUp() {
        docu = new DocumentMetadata("name", "txt", "txt", Long.valueOf(16534), "b/b/");
        optional = Optional.of(docu);

        // Reset mocks before each test
        Mockito.reset(workflow, userService, facade);
    }

    @Test
    void signByIdNullDocument() throws Exception {
        Optional<DocumentMetadata> e = Optional.empty();
        Long id = Long.valueOf(777);
        Mockito.when(facade.getById(id)).thenReturn(e);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("File not found", result.getResponse().getContentAsString());
    }

    @Test
    void signByIdValidDocumentUserNotFound() throws Exception {
        Long id = Long.valueOf(777);
        Long userId = Long.valueOf(777);

        // Mock document exists
        Mockito.when(facade.getById(id)).thenReturn(optional);
        // Mock user not found
        Mockito.when(userService.getUserById(userId)).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());
    }

    @Test
    void signByEmail() {
        // Implementation for signByEmail test
    }

    @Test
    void signByDept() {
        // Implementation for signByDept test
    }
}