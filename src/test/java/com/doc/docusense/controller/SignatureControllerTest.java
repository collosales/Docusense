package com.doc.docusense.controller;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.UserService;
import com.doc.docusense.workflow.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


@ExtendWith(SpringExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SuppressWarnings("OptionalGetWithoutIsPresent")
@WebMvcTest(SignatureController.class)
class SignatureControllerTest {


    @Autowired
    private transient MockMvc mockMvc;

    @MockBean
    private Workflow workflow;
    @MockBean(name = "userService")
    private UserService userService;
    @MockBean
    private DocumentFacade facade;
    Optional<DocumentMetadata> optional;

    DocumentMetadata docu;
    @BeforeEach
    void setUp() {
        docu = new DocumentMetadata("name", "txt", "txt", Long.valueOf(16534), "b/b/");
        optional = Optional.of(docu);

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
        assertEquals(result.getResponse().getStatus(), 404);
    }

    @Test
    void signByEmail() {
    }

    @Test
    void signByDept() {
    }
}