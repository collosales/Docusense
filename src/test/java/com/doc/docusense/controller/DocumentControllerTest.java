package com.doc.docusense.controller;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataResponse;
import com.doc.docusense.facade.DocumentFacade;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentController.class)
@Import(DocumentControllerTest.MockConfig.class)
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @InjectMocks
    private DocumentController control;

//    @MockBean //will need a different option at some point since this is marked as deprecated
//    private FileFacade facade;

    @Autowired
    private DocumentFacade facade;

    private DocumentMetadata documentMetadata;
    private DocumentMetadata documentMetadata2;

    @TestConfiguration
    static class MockConfig {
        @Bean
        public DocumentFacade documentFacade() {
            return mock(DocumentFacade.class);
        }
    }

    @BeforeEach
    void setup(){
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
    }

    @Test
    void getById() {
        when(facade.saveFile(Mockito.any())).thenReturn("/uploads/documents/DocuIntelligence.pdf");
        control.uploadFile(documentMetadata);
        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        assertEquals(ResponseEntity.ok(documentMetadata),control.getById(documentMetadata.getId()));
    }

    @Test
    void nullGetById() {
        when(facade.post(Mockito.any())).thenReturn(documentMetadata);
        control.add(documentMetadata);
        when(facade.getById(documentMetadata.getId())).thenReturn(null);
        assertEquals(ResponseEntity.badRequest().build(),control.getById(documentMetadata.getId()));
    }

    @Test
    void addDocument() {
        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
        when(facade.post(Mockito.any())).thenReturn(documentMetadata);
        control.add(documentMetadata);
        Mockito.verify(facade).post(documentMetadata);
    }

    @Test
    void update() {
        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        when(facade.update(documentMetadata.getId(), documentMetadata)).thenReturn(true);
        control.add(documentMetadata);
        documentMetadata.setSize(204800);
        control.update(documentMetadata.getId(), documentMetadata);
        Mockito.verify(facade).update(documentMetadata.getId(), documentMetadata);
    }

    @Test
    void notUpdate() {
        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        when(facade.update(documentMetadata.getId(), documentMetadata)).thenReturn(false);
        control.add(documentMetadata);
        documentMetadata.setSize(204800);
        control.update(documentMetadata.getId(), documentMetadata);
        Mockito.verify(facade).update(documentMetadata.getId(), documentMetadata);
        assertEquals(ResponseEntity.notFound().build(), control.update(documentMetadata.getId(), documentMetadata));
    }

    @Test
    void nullUpdate() {
        when(facade.isValidDocument(documentMetadata)).thenReturn(false);
        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        control.add(documentMetadata);
        documentMetadata.setSize(204800);
        control.update(documentMetadata.getId(), documentMetadata);
        Mockito.verify(facade, never()).update(documentMetadata.getId(), documentMetadata);
        assertEquals(ResponseEntity.badRequest().build(), control.update(documentMetadata.getId(), documentMetadata));
    }

    @Test
    void delete() {
        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
        when(facade.delete(documentMetadata.getId())).thenReturn(true);
        control.add(documentMetadata);
        control.delete(documentMetadata.getId());
        Mockito.verify(facade).delete(documentMetadata.getId());
    }
    @Test
    void nullDelete() {
        when(facade.getById(documentMetadata.getId())).thenReturn(null);
        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
        control.add(documentMetadata);
        control.delete(documentMetadata.getId());
        Mockito.verify(facade).getById(documentMetadata.getId());
        Mockito.verify(facade, never()).delete(documentMetadata.getId());
        assertEquals(ResponseEntity.notFound().build(), control.delete(documentMetadata.getId()));
    }
    @Test
    void notDelete() {
        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        when(facade.isValidDocument(documentMetadata)).thenReturn(false);
        control.add(documentMetadata);
        control.delete(documentMetadata.getId());
        Mockito.verify(facade).getById(documentMetadata.getId());
        Mockito.verify(facade).delete(documentMetadata.getId());
        assertEquals(ResponseEntity.badRequest().build(), control.delete(documentMetadata.getId()));
    }
    @Test
    void getAll() {
        List<DocumentMetadata> testList = new ArrayList<>();
        testList.add(documentMetadata);
        testList.add(documentMetadata2);
        when(facade.getAll()).thenReturn(testList);
        assertEquals(testList, control.getAll().getBody());
        Mockito.verify(facade).getAll();
    }

    @AfterEach
    public void tearDown() {
        Mockito.reset(facade);
    }

    @WithMockUser
    @Test
    void testDetectEndpointReturnsMetadata() throws Exception {
        DocumentMetadataResponse response = new DocumentMetadataResponse();
       response.setDocumentname("test.txt");
       response.setMimeType("text/plain");
        response.setStatus("success");

       when(facade.detectFile("uploads/test.txt")).thenReturn(response);

       mockMvc.perform(get("/api/documents/detect")
                       .param("documentname", "test.txt"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.documentname").value("test.txt"))
               .andExpect(jsonPath("$.mimeType").value("text/plain"));
    }
}
