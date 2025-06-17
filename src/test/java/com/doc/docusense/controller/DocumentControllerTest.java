package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Status;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.DocumentService;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import com.doc.docusense.workflow.Workflow;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DocumentControllerTest {

    private MockMvc mockMvc;
    @Mock
    private Workflow workflow;
    @Mock
    private UserService userMockService;
    @Mock
    private DocumentService documentService;
    @Mock
    private DocumentFacade mockFacade;
    @InjectMocks
    private DocumentController control;

    private User user;
    private DocumentMetadata documentMetadata;
    private DocumentMetadata documentMetadata2;
    private DocumentMetadataDTO documentMetadataDTO;

    @BeforeEach
    void setup(){
        user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        documentMetadata2 = new DocumentMetadata("DocuIntelligence.docx",
                "application/docx",
                "docx",
                204800,
                "/uploads/documents/DocuIntelligence.docx");
        documentMetadata.setUploader(user);
        documentMetadata2.setUploader(user);
        documentMetadataDTO = new DocumentMetadataDTO(documentMetadata, "OK");
        mockMvc = MockMvcBuilders.standaloneSetup(control).build();
    }

//    @Test
//    void getByPath() throws Exception {
//        String path = "/uploads/documents/DocuIntelligence.pdf";
//        when(mockFacade.detectFile(anyString(), user)).thenReturn(documentMetadataDTO);
//        mockMvc.perform(get("/api/documents/{path}", path)
//                        .contentType(MediaType.APPLICATION_JSON))
//                        .andExpect(status().isOk())
//                        .andExpect(jsonPath("$.id").value(0))
//                        .andExpect(jsonPath("$.filename").value("DocuIntelligence.pdf"))
//                        .andExpect(jsonPath("$.mimeType").value("application/pdf"))
//                        .andExpect(jsonPath("$.extension").value("pdf"))
//                        .andExpect(jsonPath("$.size").value(102400))
//                        .andExpect(jsonPath("$.path").value("/uploads/documents/DocuIntelligence.pdf"))
//                        .andReturn();
//    }
//
//    @Test
//    void getByPathError() throws Exception{
//        documentMetadataDTO.setStatus("error: unknown");
//        String path = "DocuIntelligence.pdf";
//        when(mockFacade.detectFile(anyString(), user)).thenReturn(documentMetadataDTO);
//        mockMvc.perform(get("/api/documents/{path}", path)
//                        .contentType(MediaType.APPLICATION_JSON))
//                .andExpect(status().isBadRequest())
//                .andExpect(content().string(containsString("error: unknown")))
//                .andReturn();
//    }
//
//    @Test
//    void uploadDocument() throws Exception {
//        MockMultipartFile mockDocument = new MockMultipartFile(
//                "document",
//                "DocuIntelligence.pdf",
//                "application/pdf",
//                new byte[102400]
//        );
//
//        when(mockFacade.saveFile(any(MultipartFile.class), user)).thenReturn(documentMetadataDTO);
//
//        mockMvc.perform(multipart("/api/documents/upload")
//                        .file(mockDocument)
//                        .contentType(MediaType.MULTIPART_FORM_DATA))
//                .andExpect(status().isOk())
//                .andExpect(content().string(containsString("Uploaded successfully")))
//                .andExpect(content().string(containsString("DocuIntelligence.pdf")))
//                .andReturn();
//
//        verify(mockFacade, times(1)).saveFile(any(MultipartFile.class), user);
//    }
//
//    @Test
//    void uploadDocumentIOErr() throws Exception {
//        MockMultipartFile mockDocument = new MockMultipartFile(
//                "document",
//                "DocuIntelligence.pdf",
//                "application/pdf",
//                new byte[102400]
//        );
//
//        doThrow(new IOException("IO error unknown cause")).when(mockFacade).saveFile(any(MultipartFile.class), any(User.class));
//        when(userMockService.findByEmail(any(String.class))).thenReturn(Optional.of(user));
//        mockMvc.perform(multipart("/api/documents/upload")
//                        .file(mockDocument)
//                        .contentType(MediaType.MULTIPART_FORM_DATA))
//                .andExpect(status().is5xxServerError())
//                .andExpect(content().string(containsString("Error saving file: ")))
//                .andExpect(content().string(containsString("IO error unknown cause")));
//
//        verify(mockFacade, times(1)).saveFile(any(MultipartFile.class), user);
//    }
//
//    @Test
//    void uploadDocumentErr() throws Exception {
//        MockMultipartFile mockDocument = new MockMultipartFile(
//                "document",
//                "DocuIntelligence.pdf",
//                "application/pdf",
//                new byte[102400]
//        );
//
//        doThrow(new Exception("normal error unknown cause")).when(mockFacade).saveFile(any(MultipartFile.class), user);
//
//        mockMvc.perform(multipart("/api/documents/upload")
//                        .file(mockDocument)
//                        .contentType(MediaType.MULTIPART_FORM_DATA))
//                .andExpect(status().is5xxServerError())
//                .andExpect(content().string(containsString("Unexpected error: ")))
//                .andExpect(content().string(containsString("normal error unknown cause")));
//
//        verify(mockFacade, times(1)).saveFile(any(MultipartFile.class), user);
//    }


    @Test
    void searchByKeyword() throws Exception {
        List<DocumentMetadata> testList = new ArrayList<>();
        testList.add(documentMetadata);
        testList.add(documentMetadata2);
        when(mockFacade.searchByFileNameKeyword("Docusense")).thenReturn(testList);
        mockMvc.perform(get("/api/documents/search")
                        .param("keyword", "Docusense")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].filename").value("DocuIntelligence.pdf"))
                .andExpect(jsonPath("$[1].filename").value("DocuIntelligence.docx"))
                .andReturn();
        verify(mockFacade, times(1)).searchByFileNameKeyword("Docusense");
    }

    @Test
    void getDocumentsByUser() throws Exception {
        List<DocumentMetadata> testList = new ArrayList<>();
        testList.add(documentMetadata);
        testList.add(documentMetadata2);
        String emailer = "harshm1624@gmail.com";
        when(mockFacade.getDocumentsByUser(emailer)).thenReturn(testList);
        mockMvc.perform(get("/api/documents/user/{email}", emailer)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].filename").value("DocuIntelligence.pdf"))
                .andExpect(jsonPath("$[1].filename").value("DocuIntelligence.docx"))
                .andReturn();
        verify(mockFacade, times(1)).getDocumentsByUser(emailer);
    }

    @Test
    void getDocumentsByExtension() throws Exception {
        List<DocumentMetadata> testList = new ArrayList<>();
        testList.add(documentMetadata);
        String extension = "pdf";
        when(mockFacade.getDocumentsByExtension(extension)).thenReturn(testList);
        mockMvc.perform(get("/api/documents/extensions/{extension}", extension)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].filename").value("DocuIntelligence.pdf"))
                .andReturn();
        verify(mockFacade, times(1)).getDocumentsByExtension(extension);
    }

//    @Test
//    void detectDocumentType() throws Exception {
//        when(mockFacade.detectFile(anyString())).thenReturn(documentMetadataDTO);
//        mockMvc.perform(get("/api/documents/detect")
//                        .queryParam("filename", "DocuIntelligence.pdf")
//                        .contentType(MediaType.APPLICATION_JSON))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.documentMetadata.filename").value("DocuIntelligence.pdf"));
//        verify(mockFacade, times(1)).detectFile(anyString());
//    }
//
//    @Test
//    void detectNotDocumentType() throws Exception {
//        documentMetadataDTO.setStatus("error: unknown");
//        when(mockFacade.detectFile(anyString())).thenReturn(documentMetadataDTO);
//        mockMvc.perform(get("/api/documents/detect")
//                        .queryParam("filename", "DocuIntelligence.pdf")
//                        .contentType(MediaType.APPLICATION_JSON))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.documentMetadata.filename").value("DocuIntelligence.pdf"));
//        verify(mockFacade, times(1)).detectFile(anyString());
//    }

    @Test
    void getStatus() throws Exception {
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(workflow.checkAndUpdateStatus(documentMetadata)).thenReturn(Status.UPLOADED);
        mockMvc.perform(get("/api/documents/workflow/{docuId}", documentMetadata.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("UPLOADED")));
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(workflow, times(1)).checkAndUpdateStatus(documentMetadata);
    }

    @Test
    void getStatus2() throws Exception {
        documentMetadata.setCustom_workflow(true);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        mockMvc.perform(get("/api/documents/workflow/{docuId}", documentMetadata.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("")));
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
    }

    @Test
    void getNotStatus() throws Exception {
        when(mockFacade.getById(anyLong())).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/documents/workflow/{docuId}", documentMetadata.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("File not found")));
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(workflow, never()).checkAndUpdateStatus(any());
    }

    @Test
    void createWorkflow() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        when(workflow.createIdWorkflow(any(), any())).thenReturn(true);
        when(userMockService.validate(0)).thenReturn(true);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByIds", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("idList", user.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(userMockService, times(1)).getUserById(anyLong());
        verify(workflow, times(1)).createIdWorkflow(any(),any());
        verify(userMockService, times(1)).validate(anyLong());
    }

    @Test
    void createWorkflowNoFile() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.empty());
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByIds", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("idList", user.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("File not found")));
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(userMockService, never()).getUserById(anyLong());
        verify(workflow, never()).createIdWorkflow(any(),any());
        verify(userMockService, never()).validate(anyLong());
    }

    @Test
    void createWorkflowNoUser() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.empty());
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByIds", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("idList", user.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("User not found")));
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(userMockService, times(1)).getUserById(anyLong());
        verify(workflow, never()).createIdWorkflow(any(),any());
        verify(userMockService, never()).validate(anyLong());
    }

    @Test
    void createWorkflowEmptyList() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByIds", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("idList", "")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("Targets list is empty")));
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(userMockService, times(1)).getUserById(anyLong());
        verify(workflow, never()).createIdWorkflow(any(),any());
        verify(userMockService, never()).validate(anyLong());
    }

    @Test
    void createWorkflowNotAdmin() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        when(userMockService.validate(0)).thenReturn(false);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByIds", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("idList", user.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Not an admin")));
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(userMockService, times(1)).getUserById(anyLong());
        verify(workflow, never()).createIdWorkflow(any(),any());
        verify(userMockService, times(1)).validate(anyLong());
    }

    @Test
    void createWorkflowErr() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        doThrow(new NoSuchElementException("Not found")).when(workflow).createIdWorkflow(any(), any());
        when(userMockService.validate(0)).thenReturn(true);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByIds", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("idList", user.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("User not found")));
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(userMockService, times(1)).getUserById(anyLong());
        verify(workflow, times(1)).createIdWorkflow(any(),any());
        verify(userMockService, times(1)).validate(anyLong());
    }

    @Test
    void createWorkflowByEmails() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        when(workflow.createEmailWorkflow(any(), any())).thenReturn(true);
        when(userMockService.validate(0)).thenReturn(true);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByEmail", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("emailList", user.getEmail())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(userMockService, times(1)).getUserById(anyLong());
        verify(workflow, times(1)).createEmailWorkflow(any(),any());
        verify(userMockService, times(1)).validate(anyLong());
    }

    @Test
    void createWorkflowByEmailsNoFile() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.empty());
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByEmail", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("emailList", user.getEmail())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("File not found")));
    }

    @Test
    void createWorkflowByEmailsNoUser() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.empty());
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByEmail", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("emailList", user.getEmail())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("User not found")));
    }

    @Test
    void createWorkflowByEmailsEmptyList() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByEmail", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("emailList", "")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("Targets list is empty")));
    }

    @Test
    void createWorkflowByEmailsNotAdmin() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        when(userMockService.validate(0)).thenReturn(false);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByEmail", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("emailList", user.getEmail())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Not an admin")));
    }

    @Test
    void createWorkflowByEmailsErr() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        doThrow(new NoSuchElementException("Not found")).when(workflow).createEmailWorkflow(any(), any());
        when(userMockService.validate(0)).thenReturn(true);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByEmail", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("emailList", user.getEmail())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("User not found")));
    }

    @Test
    void createWorkflowByDept() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        when(workflow.createDeptWorkflow(any(), any())).thenReturn(true);
        when(userMockService.validate(0)).thenReturn(true);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByDepts", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("deptList", user.getDept().name())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
        verify(mockFacade, times(1)).getById(documentMetadata.getId());
        verify(userMockService, times(1)).getUserById(anyLong());
        verify(workflow, times(1)).createDeptWorkflow(any(),any());
        verify(userMockService, times(1)).validate(anyLong());
    }

    @Test
    void createWorkflowByDeptNoFile() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.empty());
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByDepts", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("deptList", user.getDept().name())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("File not found")));
    }

    @Test
    void createWorkflowByDeptNoUser() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.empty());
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByDepts", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("deptList", user.getDept().name())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("User not found")));
    }

    @Test
    void createWorkflowByDeptEmptyList() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByDepts", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("deptList", "")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("Targets not found")));
    }

    @Test
    void createWorkflowByDeptNotAdmin() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        when(userMockService.validate(0)).thenReturn(false);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByDepts", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("deptList", user.getDept().name())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("Not an admin")));
    }

    @Test
    void createWorkflowByDeptErr() throws Exception {
        user.setId((long) 0);
        when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
        when(userMockService.getUserById(anyLong())).thenReturn(Optional.of(user));
        doThrow(new NoSuchElementException("Not found")).when(workflow).createDeptWorkflow(any(), any());
        when(userMockService.validate(0)).thenReturn(true);
        mockMvc.perform(put("/api/documents/workflow/{docuId}/createByDepts", documentMetadata.getId())
                        .param("userId", user.getId().toString())
                        .param("deptList", user.getDept().name())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(containsString("User not found")));
    }

    @Test
    void testGetDocumentMetadataFound() {
        // Given
        long documentId = 1L;
        DocumentMetadata metadata = new DocumentMetadata();
        metadata.setId(documentId);  // Assuming it has a setId
        given(mockFacade.getById(documentId)).willReturn(Optional.of(metadata));

        // When
        ResponseEntity<DocumentMetadataDTO> response = control.getDocumentMetadata(documentId);

        // Then
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(documentId, response.getBody().getDocumentMetadata().getId());
    }

    @Test
    void testGetDocumentMetadataNotFound() {
        // Given
        long documentId = 999L;
        given(mockFacade.getById(documentId)).willReturn(Optional.empty());

        // When
        ResponseEntity<DocumentMetadataDTO> response = control.getDocumentMetadata(documentId);

        // Then
        assertEquals(404, response.getStatusCodeValue());
        assertNull(response.getBody());
    }

//    @Test
//    void getMyFiles() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
//                    .thenReturn(user.getEmail());
//            when(workflow.getAllMine(anyString())).thenReturn(List.of(documentMetadata, documentMetadata2));
//            when(userMockService.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
//            mockMvc.perform(get("/api/documents/mine", documentMetadata.getId())
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$").isArray())
//                    .andExpect(jsonPath("$.length()").value(2))
//                    .andExpect(jsonPath("$[0].filename").value("DocuIntelligence.pdf"))
//                    .andExpect(jsonPath("$[1].filename").value("DocuIntelligence.docx"));
//            verify(workflow).getAllMine(anyString());
//        }
//    }
//
//    @Test
//    void getMyFilesException() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
//                    .thenReturn(user.getEmail());
//            when(workflow.getAllMine(anyString())).thenThrow(new NoSuchElementException());
//            mockMvc.perform(get("/api/documents/mine", documentMetadata.getId())
//                            .contentType(MediaType.APPLICATION_JSON))
//                    .andExpect(status().isNotFound())
//                    .andExpect(content().string(containsString("Files not found")));
//            verify(workflow).getAllMine(anyString());
//        }
//    }

    @Test
    void createMixedCustomWorkflow() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            when(workflow.eStatusByDocAndName(any(DocumentMetadata.class), anyString())).thenReturn(true);
            mockMvc.perform(put("/api/documents/" + documentMetadata.getId() + "/customWdocuId")
                            .param("title", documentMetadata.getFilename())
                            .param("emails", user.getEmail())
                            .param("depts", user.getDept().toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Email workflow created successfully")));
            verify(workflow).addCustomStatus(documentMetadata, documentMetadata.getFilename(), List.of(user.getEmail()), List.of(user.getDept()));
        }
    }

    @Test
    void createMixedCustomWorkflowNoDocu() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.empty());
            mockMvc.perform(put("/api/documents/" + documentMetadata.getId() + "/customWdocuId")
                            .param("title", documentMetadata.getFilename())
                            .param("emails", user.getEmail())
                            .param("depts", user.getDept().toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string(containsString("File not found")));
        }
    }

    @Test
    void createMixedCustomWorkflowNoTitle() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            mockMvc.perform(put("/api/documents/" + documentMetadata.getId() + "/customWdocuId")
                            .param("emails", user.getEmail())
                            .param("depts", user.getDept().toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().is4xxClientError())
                    .andExpect(content().string(containsString("Missing required parameter: title")));
        }
    }

    @Test
    void createMixedCustomWorkflowNoTitle2() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            mockMvc.perform(put("/api/documents/" + documentMetadata.getId() + "/customWdocuId")
                            .param("title", " ")
                            .param("emails", user.getEmail())
                            .param("depts", user.getDept().toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().is4xxClientError())
                    .andExpect(content().string(containsString("Missing required parameter: title")));
        }
    }

    @Test
    void createMixedCustomWorkflowExistingstatus() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            mockMvc.perform(put("/api/documents/" + documentMetadata.getId() + "/customWdocuId")
                            .param("title", documentMetadata.getFilename())
                            .param("emails", user.getEmail())
                            .param("depts", user.getDept().toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isMethodNotAllowed())
                    .andExpect(content().string(containsString("Status already exists.")));
        }
    }

    @Test
    void createMixedCustomWorkflowException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            when(workflow.eStatusByDocAndName(any(DocumentMetadata.class), anyString())).thenReturn(true);
            doThrow(new NoSuchElementException()).when(workflow).addCustomStatus(any(), any(), any(), any());
            mockMvc.perform(put("/api/documents/" + documentMetadata.getId() + "/customWdocuId")
                            .param("title", documentMetadata.getFilename())
                            .param("emails", user.getEmail())
                            .param("depts", user.getDept().toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().is5xxServerError())
                    .andExpect(content().string(containsString("Error creating email workflow: ")));
        }
    }


    @Test
    void createEmailCustomWorkflow() throws Exception{
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            when(workflow.eStatusByDocAndName(any(DocumentMetadata.class), anyString())).thenReturn(true);
            mockMvc.perform(put("/api/documents/" + documentMetadata.getId() + "/customWdocuIdEmail")
                            .param("title", documentMetadata.getFilename())
                            .param("emails", user.getEmail())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Email workflow created successfully")));
            verify(workflow).addCustomStatus(documentMetadata, documentMetadata.getFilename(), List.of(user.getEmail()), List.of());
        }
    }

    @Test
    void createDeptsCustomWorkflow() throws Exception{
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            when(workflow.eStatusByDocAndName(any(DocumentMetadata.class), anyString())).thenReturn(true);
            mockMvc.perform(put("/api/documents/" + documentMetadata.getId() + "/customWdocuIdDept")
                            .param("title", documentMetadata.getFilename())
                            .param("depts", user.getDept().toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("Email workflow created successfully")));
            verify(workflow).addCustomStatus(documentMetadata, documentMetadata.getFilename(), List.of(), List.of(user.getDept()));
        }
    }

    @Test
    void reset() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            mockMvc.perform(post("/api/documents/" + documentMetadata.getId() + "/reset")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNonAuthoritativeInformation())
                    .andExpect(content().string(containsString("Document reevaluation has started")));
            verify(mockFacade).getById(anyLong());
            verify(workflow).reapprove(any());
        }
    }

    @Test
    void resetFileNotFound() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(user.getEmail());
            when(mockFacade.getById(anyLong())).thenReturn(Optional.empty());
            mockMvc.perform(post("/api/documents/" + documentMetadata.getId() + "/reset")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string(containsString("File not found")));
            verify(mockFacade).getById(anyLong());
            verify(workflow, never()).reapprove(any());
        }
    }

    @Test
    void resetUserNotFound() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn(null);
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            mockMvc.perform(post("/api/documents/" + documentMetadata.getId() + "/reset")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string(containsString("User not found")));
            verify(mockFacade).getById(anyLong());
            verify(workflow, never()).reapprove(any());
        }
    }

    @Test
    void resetUserNotFound2() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(any()))
                    .thenReturn("");
            when(mockFacade.getById(anyLong())).thenReturn(Optional.of(documentMetadata));
            mockMvc.perform(post("/api/documents/" + documentMetadata.getId() + "/reset")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(content().string(containsString("User not found")));
            verify(mockFacade).getById(anyLong());
            verify(workflow, never()).reapprove(any());
        }
    }

    @Test
    void delete() {
        when(mockFacade.getById(documentMetadata.getId())).thenReturn(Optional.of(documentMetadata));
        when(mockFacade.delete(documentMetadata.getId())).thenReturn(true);
        control.delete(documentMetadata.getId());
        verify(mockFacade).delete(documentMetadata.getId());
        assertEquals(ResponseEntity.ok(documentMetadata), control.delete(documentMetadata.getId()));
    }


    @Test
    void nullDelete() {
        when(mockFacade.getById(documentMetadata.getId())).thenReturn(Optional.empty());
        when(mockFacade.delete(documentMetadata.getId())).thenReturn(true);
        control.delete(documentMetadata.getId());
        verify(mockFacade, never()).delete(documentMetadata.getId());
        assertEquals(ResponseEntity.notFound().build(), control.delete(documentMetadata.getId()));
    }
    @Test
    void notDelete() {
        when(mockFacade.getById(documentMetadata.getId())).thenReturn(Optional.of(documentMetadata));
        when(mockFacade.isValidDocument(documentMetadata)).thenReturn(false);
        control.delete(documentMetadata.getId());
        verify(mockFacade).delete(documentMetadata.getId());
        assertEquals(ResponseEntity.badRequest().build(), control.delete(documentMetadata.getId()));
    }
    @Test
    void getAll() {
        List<DocumentMetadata> testList = new ArrayList<>();
        testList.add(documentMetadata);
        testList.add(documentMetadata2);
        when(mockFacade.getAll()).thenReturn(testList);
        assertEquals(testList, control.getAll().getBody());
        verify(mockFacade).getAll();
    }

    @AfterEach
    public void tearDown() {
        Mockito.reset(mockFacade);
    }
}