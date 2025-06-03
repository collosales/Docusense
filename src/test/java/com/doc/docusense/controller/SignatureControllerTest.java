package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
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

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    // Tests for signById method
    @Test
    void signByIdNullDocument() throws Exception {
        Optional<DocumentMetadata> e = Optional.empty();
        Long id = Long.valueOf(777);
        Mockito.when(facade.getById(id)).thenReturn(e);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .queryParam("userId", "777")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("File not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        //Mockito.verify(userService, Mockito.never()).getUserById(Mockito.any());
        Mockito.verify(workflow, Mockito.never()).hasSignedDocuId(Mockito.any(), Mockito.any());
    }

    @Test
    void signByIdUserNotFound() throws Exception {
        Long id = Long.valueOf(777);
        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/" + id)
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(workflow, Mockito.never()).hasSignedDocuId(Mockito.any(), Mockito.any());
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(Mockito.any(), Mockito.any());
    }

    @Test
    void signByIdSuccessfulSigning() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = Mockito.mock(User.class);
        Mockito.when(mockUser.getEmail()).thenReturn("test@example.com");

        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
        Mockito.when(workflow.hasSignedDocuId("test@example.com", id)).thenReturn(true);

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
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(Mockito.any(), Mockito.any());
    }

    @Test
    void signByIdFallbackToDepartment() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = Mockito.mock(User.class);
        Dept mockDept = Mockito.mock(Dept.class);
        Mockito.when(mockUser.getEmail()).thenReturn("test@example.com");
        Mockito.when(mockUser.getDept()).thenReturn(mockDept);

        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.when(workflow.hasSignedDept(mockDept, id)).thenReturn(true);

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
        User mockUser = Mockito.mock(User.class);
        Dept mockDept = Mockito.mock(Dept.class);
        Mockito.when(mockUser.getEmail()).thenReturn("test@example.com");
        Mockito.when(mockUser.getDept()).thenReturn(mockDept);

        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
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
        Mockito.when(facade.getById(id)).thenReturn(e);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("File not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService, Mockito.never()).getUserByEmail(Mockito.any());
        Mockito.verify(workflow, Mockito.never()).hasSignedDocuId(Mockito.any(), Mockito.any());
    }

    @Test
    void signByEmailUserNotFound() throws Exception {
        Long id = Long.valueOf(777);
        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserByEmail("test@example.com")).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserByEmail("test@example.com");
        Mockito.verify(workflow, Mockito.never()).hasSignedDocuId(Mockito.any(), Mockito.any());
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(Mockito.any(), Mockito.any());
    }

    @Test
    void signByEmailSuccessfulSigning() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = Mockito.mock(User.class);
        //Mockito.when(mockUser.getEmail()).thenReturn("test@example.com");

        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserByEmail("test@example.com")).thenReturn(Optional.of(mockUser));
        Mockito.when(workflow.hasSignedDocuId("test@example.com", id)).thenReturn(true);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        //Mockito.verify(userService).getUserByEmail("test@example.com");
        //Mockito.verify(mockUser).getEmail();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(Mockito.any(), Mockito.any());
    }

    @Test
    void signByEmailFallbackToDepartment() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = Mockito.mock(User.class);
        Dept mockDept = Mockito.mock(Dept.class);
        //Mockito.when(mockUser.getEmail()).thenReturn("test@example.com");
        Mockito.when(mockUser.getDept()).thenReturn(mockDept);

        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserByEmail("test@example.com")).thenReturn(Optional.of(mockUser));
        Mockito.doThrow(new NoSuchElementException()).when(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.when(workflow.hasSignedDept(mockDept, id)).thenReturn(true);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/email")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserByEmail("test@example.com");
        //Mockito.verify(mockUser).getEmail();
        //Mockito.verify(mockUser).getDept();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow).hasSignedDept(mockDept, id);
    }

    @Test
    void signByEmailSignatureNotValid() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = Mockito.mock(User.class);
        Dept mockDept = Mockito.mock(Dept.class);
        //Mockito.when(mockUser.getEmail()).thenReturn("test@example.com");
        Mockito.when(mockUser.getDept()).thenReturn(mockDept);

        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserByEmail("test@example.com")).thenReturn(Optional.of(mockUser));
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
        Mockito.verify(userService).getUserByEmail("test@example.com");
        //Mockito.verify(mockUser).getEmail();
        //Mockito.verify(mockUser).getDept();
        Mockito.verify(workflow).hasSignedDocuId("test@example.com", id);
        Mockito.verify(workflow).hasSignedDept(mockDept, id);
    }

    // Tests for signByDept method
    @Test
    void signByDeptNullDocument() throws Exception {
        Optional<DocumentMetadata> e = Optional.empty();
        Long id = Long.valueOf(777);
        Mockito.when(facade.getById(id)).thenReturn(e);

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/dept")
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("File not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService, Mockito.never()).getUserById(Mockito.anyLong());
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(Mockito.any(), Mockito.any());
    }

    @Test
    void signByDeptUserNotFound() throws Exception {
        Long id = Long.valueOf(777);
        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/" + id + "/dept")
                        .param("userId", "777")
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());

        // Verify interactions
        Mockito.verify(facade).getById(id);
        Mockito.verify(userService).getUserById(Long.valueOf(777));
        Mockito.verify(workflow, Mockito.never()).hasSignedDept(Mockito.any(), Mockito.any());
    }

    @Test
    void signByDeptSuccessfulSigning() throws Exception {
        Long id = Long.valueOf(777);
        User mockUser = Mockito.mock(User.class);
        Dept mockDept = Mockito.mock(Dept.class);
        Mockito.when(mockUser.getDept()).thenReturn(mockDept);

        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
        Mockito.when(workflow.hasSignedDept(mockDept, id)).thenReturn(true);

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
        User mockUser = Mockito.mock(User.class);
        Dept mockDept = Mockito.mock(Dept.class);
        Mockito.when(mockUser.getDept()).thenReturn(mockDept);

        Mockito.when(facade.getById(id)).thenReturn(optional);
        Mockito.when(userService.getUserById(Long.valueOf(777))).thenReturn(Optional.of(mockUser));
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
    void createWorkflowTest() throws Exception {
        docu.setId(0);
        User user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        user.setId((long) 0);

        Mockito.when(facade.getById(docu.getId())).thenReturn(optional);
        Mockito.when(userService.getUserById(user.getId())).thenReturn(Optional.of(user));

        MvcResult result = mockMvc.perform(post("/api/sign/workflow/" + docu.getId() + "/test/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(200, result.getResponse().getStatus());

        Mockito.verify(facade).getById(docu.getId());
        Mockito.verify(userService).getUserById(user.getId());
        Mockito.verify(workflow).createIdWorkflow(List.of(user.getId()), optional.get());
    }

    @Test
    void createWorkflowTestFileNotFound() throws Exception {
        docu.setId(0);
        User user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        user.setId((long) 0);
        Mockito.when(facade.getById(docu.getId())).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/workflow/" + docu.getId() + "/test/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(404, result.getResponse().getStatus());
        assertEquals("File not found", result.getResponse().getContentAsString());

        Mockito.verify(facade).getById(docu.getId());
        Mockito.verify(userService, Mockito.never()).getUserById(Mockito.anyLong());
        Mockito.verify(workflow, Mockito.never()).createIdWorkflow(Mockito.any(), Mockito.any());
    }

    @Test
    void createWorkflowTestUserNotFound() throws Exception {
        docu.setId(0);
        User user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        user.setId((long) 0);
        Mockito.when(facade.getById(docu.getId())).thenReturn(optional);
        Mockito.when(userService.getUserById(user.getId())).thenReturn(Optional.empty());

        MvcResult result = mockMvc.perform(post("/api/sign/workflow/" + docu.getId() + "/test/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());

        Mockito.verify(facade).getById(docu.getId());
        Mockito.verify(userService).getUserById(user.getId());
        Mockito.verify(workflow, Mockito.never()).createIdWorkflow(Mockito.any(), Mockito.any());
    }

    @Test
    void createWorkflowTestExceptionCreated() throws Exception {
        docu.setId(0);
        User user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        user.setId((long) 0);
        Mockito.when(facade.getById(docu.getId())).thenReturn(optional);
        Mockito.when(userService.getUserById(user.getId())).thenReturn(Optional.of(user));
        Mockito.doThrow(new NoSuchElementException()).when(workflow).createIdWorkflow(List.of(user.getId()), docu);

        MvcResult result = mockMvc.perform(post("/api/sign/workflow/" + docu.getId() + "/test/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        assertEquals(406, result.getResponse().getStatus());
        assertEquals("User not found", result.getResponse().getContentAsString());

        Mockito.verify(facade).getById(docu.getId());
        Mockito.verify(userService).getUserById(user.getId());
        Mockito.verify(workflow).createIdWorkflow(List.of(user.getId()), docu);
    }
}