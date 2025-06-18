package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import com.doc.docusense.workflow.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
    private User user;

    @BeforeEach
    void setUp() {
        user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        user.setAdmin(true);
        user.setVerified(true);
        user.setId((long) 0);
        docu = new DocumentMetadata("name", "txt", "txt", Long.valueOf(16534), "b/b/");
        optional = Optional.of(docu);

        // Set up MockMvc with the controller
        mockMvc = MockMvcBuilders.standaloneSetup(signatureController).build();
    }

    // Tests for signById method
    @Test
    void signByIdNullDocument() throws Exception {
        Optional<DocumentMetadata> e = Optional.empty();
        Long id = Long.valueOf(777);
        when(facade.getById(id)).thenReturn(e);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .queryParam("userId", "777")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("File not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        //Mockito.verify(userService, Mockito.never()).getUserById(Mockito.any());
        Mockito.verify(workflow, Mockito.never()).hasSignedDocuId(any(), any());
    }

    @Test
    void signByIdUserNotFound() throws Exception {
        Long id = Long.valueOf(777);
        when(facade.getById(id)).thenReturn(optional);
        when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(workflow, Mockito.never()).hasSignedDocuId(any(), any());
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(any(), any());
    }

    @Test
    void signByIdSuccessfulSigning() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = mock(User.class);
        when(mockUser.getEmail()).thenReturn("test@example.com");

        when(facade.getById(id)).thenReturn(optional);
        when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
        when(workflow.hasSignedDocuId("test@example.com", id)).thenReturn(true);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(mockUser).getEmail();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(any(), any());
    }

    @Test
    void signByIdFallbackToDepartment() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = mock(User.class);
        Dept mockDept = mock(Dept.class);
        when(mockUser.getEmail()).thenReturn("test@example.com");
        when(mockUser.getDept()).thenReturn(mockDept);

        when(facade.getById(id)).thenReturn(optional);
        when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDocuId("test@example.com", id);
        when(workflow.hasSignedDept(mockDept, id)).thenReturn(true);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(mockUser).getEmail();
        Mockito.verify(mockUser).getDept();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow).hasSignedDept(mockDept, id);
    }

    @Test
    void signByIdSignatureNotValid() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = mock(User.class);
        Dept mockDept = mock(Dept.class);
        when(mockUser.getEmail()).thenReturn("test@example.com");
        when(mockUser.getDept()).thenReturn(mockDept);

        when(facade.getById(id)).thenReturn(optional);
        when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDept(mockDept, id);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("Signature not valid for this document", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(mockUser).getEmail();
        Mockito.verify(mockUser).getDept();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow).hasSignedDept(mockDept, id);
    }

    // Tests for signByEmail method
    @Test
    void signByEmailNullDocument() throws Exception {
        Optional<DocumentMetadata> e = Optional.empty();
        Long id = Long.valueOf(777);
        when(facade.getById(id)).thenReturn(e);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("File not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService, Mockito.never()).findByEmail(any());
        Mockito.verify(workflow, Mockito.never()).hasSignedDocuId(any(), any());
    }

    @Test
    void signByEmailUserNotFound() throws Exception {
        Long id = Long.valueOf(777);
        when(facade.getById(id)).thenReturn(optional);
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).findByEmail("test@example.com");
        Mockito.verify(workflow, Mockito.never()).hasSignedDocuId(any(), any());
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(any(), any());
    }

    @Test
    void signByEmailSuccessfulSigning() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = mock(User.class);

        when(facade.getById(id)).thenReturn(optional);
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.of(mockUser));
        when(workflow.hasSignedDocuId("test@example.com", id)).thenReturn(true);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).findByEmail("test@example.com");
        Mockito.verify(mockUser, Mockito.never()).getEmail();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(any(), any());
    }

    @Test
    void signByEmailFallbackToDepartment() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = mock(User.class);
        Dept mockDept = mock(Dept.class);
        when(mockUser.getDept()).thenReturn(mockDept);

        when(facade.getById(id)).thenReturn(optional);
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.of(mockUser));
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDocuId("test@example.com", id);
        when(workflow.hasSignedDept(mockDept, id)).thenReturn(true);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).findByEmail("test@example.com");
        Mockito.verify(mockUser, Mockito.never()).getEmail();
        Mockito.verify(mockUser).getDept();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow).hasSignedDept(mockDept, id);
    }

    @Test
    void signByEmailSignatureNotValid() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = mock(User.class);
        Dept mockDept = mock(Dept.class);
        when(mockUser.getDept()).thenReturn(mockDept);

        when(facade.getById(id)).thenReturn(optional);
        when(userService.findByEmail("test@example.com")).thenReturn(Optional.of(mockUser));
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDept(mockDept, id);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("Signature not valid for this document", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).findByEmail("test@example.com");
        Mockito.verify(mockUser, Mockito.never()).getEmail();
        Mockito.verify(mockUser).getDept();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow).hasSignedDept(mockDept, id);
    }

    // Tests for signByDept method
    @Test
    void signByDeptNullDocument() throws Exception {
        Optional<DocumentMetadata> e = Optional.empty();
        Long id = Long.valueOf(777);
        when(facade.getById(id)).thenReturn(e);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/dept")
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("File not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService, Mockito.never()).getUserById(Mockito.anyLong());
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(any(), any());
    }

    @Test
    void signByDeptUserNotFound() throws Exception {
        Long id = Long.valueOf(777);
        when(facade.getById(id)).thenReturn(optional);
        when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/dept")
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(any(), any());
    }

    @Test
    void signByDeptSuccessfulSigning() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = mock(User.class);
        Dept mockDept = mock(Dept.class);
        when(mockUser.getDept()).thenReturn(mockDept);

        when(facade.getById(id)).thenReturn(optional);
        when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
        when(workflow.hasSignedDept(mockDept, id)).thenReturn(true);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/dept")
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(mockUser).getDept();
        Mockito.verify(workflow).hasSignedDept(mockDept, id);
    }

    @Test
    void signByDeptSignatureNotValid() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = mock(User.class);
        Dept mockDept = mock(Dept.class);
        when(mockUser.getDept()).thenReturn(mockDept);

        when(facade.getById(id)).thenReturn(optional);
        when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDept(mockDept, id);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/dept")
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("Signature not valid for this document", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(mockUser).getDept();
        Mockito.verify(workflow).hasSignedDept(mockDept, id);
    }

    @Test
    void signDocument() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn(user.getEmail());
            when(facade.getById(anyLong())).thenReturn(Optional.of(docu));
            when(userService.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
            when(workflow.signAny(any(), any())).thenReturn("controller");


            mockMvc.perform(post("/api/sign/this")
                            .param("docuId", "123")
                            .param("sign", "true")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Signed by " + user.getEmail() + ", via: controller"));

            verify(facade).getById(anyLong());
            verify(userService).findByEmail(anyString());
            verify(workflow).signAny(any(), any());
            verify(workflow, never()).reject(any());
        }
    }

    @Test
    void signDocumentNoDocuIdParam() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn(user.getEmail());

            mockMvc.perform(post("/api/sign/this")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string("Missing required parameters: docuId"));

        }
    }

    @Test
    void signDocumentNullEmail() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn(null);

            mockMvc.perform(post("/api/sign/this")
                            .param("docuId", "123")
                            .param("sign", "true")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().string("Not logged in"));

        }
    }

    @Test
    void signDocumentEmptyEmail() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn("");

            mockMvc.perform(post("/api/sign/this")
                            .param("docuId", "123")
                            .param("sign", "true")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().string("Not logged in"));

        }
    }

    @Test
    void signDocumentLongException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
                String token = "tokenharsh123";
                mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                        .thenReturn(token);
                mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                        .thenReturn(user.getEmail());

                mockMvc.perform(post("/api/sign/this")
                                .param("docuId", "hallo")
                                .param("sign", "true")
                                .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isNotAcceptable())
                        .andExpect(content().string("Invalid docuId parameter format"));
        }
    }

    @Test
    void signDocumentNoFile() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn(user.getEmail());
            when(facade.getById(anyLong())).thenReturn(Optional.empty());

            mockMvc.perform(post("/api/sign/this")
                            .param("docuId", "123")
                            .param("sign", "true")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string("File not found"));

            verify(facade).getById(anyLong());
        }
    }

    @Test
    void signDocumentNoUser() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn(user.getEmail());
            when(facade.getById(anyLong())).thenReturn(Optional.of(docu));
            when(userService.findByEmail(user.getEmail())).thenReturn(Optional.empty());

            mockMvc.perform(post("/api/sign/this")
                            .param("docuId", "123")
                            .param("sign", "true")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string("User not found"));

            verify(facade).getById(anyLong());
            verify(userService).findByEmail(anyString());
        }
    }

    @Test
    void signDocumentFalseSign() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn(user.getEmail());
            when(facade.getById(anyLong())).thenReturn(Optional.of(docu));
            when(userService.findByEmail(user.getEmail())).thenReturn(Optional.of(user));


            mockMvc.perform(post("/api/sign/this")
                            .param("docuId", "123")
                            .param("sign", "false")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().is4xxClientError())
                    .andExpect(content().string("Document successfully rejected"));

            verify(facade).getById(anyLong());
            verify(userService).findByEmail(anyString());
        }
    }

    @Test
    void signDocumentSignExc() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn(user.getEmail());
            when(facade.getById(anyLong())).thenReturn(Optional.of(docu));
            when(userService.findByEmail(user.getEmail())).thenReturn(Optional.of(user));


            mockMvc.perform(post("/api/sign/this")
                            .param("docuId", "123")
                            .param("sign", "hallo")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().is4xxClientError())
                    .andExpect(content().string("Invalid sign parameter format"));

            verify(facade).getById(anyLong());
            verify(userService).findByEmail(anyString());
        }
    }

    @Test
    void signDocumentExc() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "tokenharsh123";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn(token);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(anyString()))
                    .thenReturn(user.getEmail());
            when(facade.getById(anyLong())).thenReturn(Optional.of(docu));
            when(userService.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
            when(workflow.signAny(any(), any())).thenThrow(new NoSuchElementException());


            mockMvc.perform(post("/api/sign/this")
                            .param("docuId", "123")
                            .param("sign", "true")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string("Signature not found"));

            verify(facade).getById(anyLong());
            verify(userService).findByEmail(anyString());
            verify(workflow).signAny(any(), any());
            verify(workflow, never()).reject(any());
        }
    }

    @Test
    void createWorkflow() throws Exception {

        when(facade.getById(docu.getId())).thenReturn(Optional.of(docu));
        when(userService.getUserById(user.getId())).thenReturn(Optional.of(user));

        mockMvc.perform(put("/api/sign/workflow/" + docu.getId() + "/test/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError())
                //.andExpect(content().string("make success"))
        ;

        Mockito.verify(facade).getById(docu.getId());
        Mockito.verify(userService).getUserById(Mockito.anyLong());
    }

    @Test
    void createWorkflowNoFile() throws Exception {

        when(facade.getById(docu.getId())).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/sign/workflow/" + docu.getId() + "/test/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("File not found"));

        Mockito.verify(facade).getById(docu.getId());
    }

    @Test
    void createWorkflowNoUser() throws Exception {

        when(facade.getById(docu.getId())).thenReturn(Optional.of(docu));
        when(userService.getUserById(user.getId())).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/sign/workflow/" + docu.getId() + "/test/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User not found"));

        Mockito.verify(facade).getById(docu.getId());
        Mockito.verify(userService).getUserById(Mockito.anyLong());
    }

    @Test
    void createWorkflowException() throws Exception {

        when(facade.getById(docu.getId())).thenReturn(Optional.of(docu));
        when(userService.getUserById(user.getId())).thenReturn(Optional.of(user));
        //when(workflow.makeSign(any(), any())).thenThrow(new NoSuchElementException());

        mockMvc.perform(put("/api/sign/workflow/" + docu.getId() + "/test/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError())
                //.andExpect(content().string("User not found"))
        ;

        Mockito.verify(facade).getById(docu.getId());
        Mockito.verify(userService).getUserById(Mockito.anyLong());
    }

}