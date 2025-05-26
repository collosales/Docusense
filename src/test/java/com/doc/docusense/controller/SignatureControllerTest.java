package com.doc.docusense.controller;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.UserService;
import com.doc.docusense.workflow.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@ExtendWith(MockitoExtension.class)
class SignatureControllerTest {

    private MockMvc mockMvc;

    @Mock
    private Workflow workflow;

    @Mock
    private UserService userService;

    @Mock
    private DocumentFacade facade;

    @InjectMocks
    private SignatureController signatureController;

    private Optional<DocumentMetadata> optional;
    private DocumentMetadata docu;

    @BeforeEach
    void setUp() {
        docu = new DocumentMetadata("name", "txt", "txt", Long.valueOf(16534), "b/b/");
        optional = Optional.of(docu);

        // Set up MockMvc with the controller
        mockMvc = MockMvcBuilders.standaloneSetup(signatureController).build();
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
    void signByEmail() {
        // Implementation for signByEmail test
    }

    @Test
    void signByDept() {
        // Implementation for signByDept test
    }
}