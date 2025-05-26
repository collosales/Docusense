package com.doc.docusense.controller;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.UserService;
import com.doc.docusense.workflow.Workflow;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentControllerTest {
    @Mock
    private Workflow workflow;
    @Mock
    private UserService userMockService;
    @Mock
    private DocumentFacade mockFacade;
    @InjectMocks
    private DocumentController control;

    private DocumentMetadata documentMetadata;
    private DocumentMetadata documentMetadata2;
    private DocumentMetadataDTO documentMetadataDTO;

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
        documentMetadataDTO = new DocumentMetadataDTO(documentMetadata, "OK");
    }

    @Test
    void getByPath() throws IOException {
//        MockMultipartFile file = new MockMultipartFile(
//                "document",
//                "DocuIntelligence.pdf",
//                "application/pdf",
//                "Dummy content".getBytes()
//        );
//
//        when(mockFacade.saveFile(Mockito.any())).thenReturn(documentMetadataDTO);
//        control.uploadDocument(file);
        String path = "/api/documents/upload/DocuIntelligence.pdf";
        when(mockFacade.detectFile(path)).thenReturn(documentMetadataDTO);
        assertEquals(ResponseEntity.ok(documentMetadata),control.getByPath(path));
    }
//
//    @Test
//    void nullGetById() {
//        when(mockFacade.post(Mockito.any())).thenReturn(documentMetadata);
//        control.add(documentMetadata);
//        when(mockFacade.getById(documentMetadata.getId())).thenReturn(null);
//        assertEquals(ResponseEntity.badRequest().build(),control.getById(documentMetadata.getId()));
//    }
//
//    @Test
//    void addDocument() {
//        when(mockFacade.isValidDocument(documentMetadata)).thenReturn(true);
//        when(mockFacade.post(Mockito.any())).thenReturn(documentMetadata);
//        control.add(documentMetadata);
//        Mockito.verify(mockFacade).post(documentMetadata);
//    }
//
//    @Test
//    void update() {
//        when(mockFacade.isValidDocument(documentMetadata)).thenReturn(true);
//        when(mockFacade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        when(mockFacade.update(documentMetadata.getId(), documentMetadata)).thenReturn(true);
//        control.add(documentMetadata);
//        documentMetadata.setSize(204800);
//        control.update(documentMetadata.getId(), documentMetadata);
//        Mockito.verify(mockFacade).update(documentMetadata.getId(), documentMetadata);
//    }
//
//    @Test
//    void notUpdate() {
//        when(mockFacade.isValidDocument(documentMetadata)).thenReturn(true);
//        when(mockFacade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        when(mockFacade.update(documentMetadata.getId(), documentMetadata)).thenReturn(false);
//        control.add(documentMetadata);
//        documentMetadata.setSize(204800);
//        control.update(documentMetadata.getId(), documentMetadata);
//        Mockito.verify(mockFacade).update(documentMetadata.getId(), documentMetadata);
//        assertEquals(ResponseEntity.notFound().build(), control.update(documentMetadata.getId(), documentMetadata));
//    }
//
//    @Test
//    void nullUpdate() {
//        when(mockFacade.isValidDocument(documentMetadata)).thenReturn(false);
//        when(mockFacade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        control.add(documentMetadata);
//        documentMetadata.setSize(204800);
//        control.update(documentMetadata.getId(), documentMetadata);
//        Mockito.verify(mockFacade, never()).update(documentMetadata.getId(), documentMetadata);
//        assertEquals(ResponseEntity.badRequest().build(), control.update(documentMetadata.getId(), documentMetadata));
//    }
//
//    @Test
//    void delete() {
//        when(mockFacade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        when(mockFacade.isValidDocument(documentMetadata)).thenReturn(true);
//        when(mockFacade.delete(documentMetadata.getId())).thenReturn(true);
//        control.add(documentMetadata);
//        control.delete(documentMetadata.getId());
//        Mockito.verify(mockFacade).delete(documentMetadata.getId());
//    }
//    @Test
//    void nullDelete() {
//        when(mockFacade.getById(documentMetadata.getId())).thenReturn(null);
//        when(mockFacade.isValidDocument(documentMetadata)).thenReturn(true);
//        control.add(documentMetadata);
//        control.delete(documentMetadata.getId());
//        Mockito.verify(mockFacade).getById(documentMetadata.getId());
//        Mockito.verify(mockFacade, never()).delete(documentMetadata.getId());
//        assertEquals(ResponseEntity.notFound().build(), control.delete(documentMetadata.getId()));
//    }
//    @Test
//    void notDelete() {
//        when(mockFacade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        when(mockFacade.isValidDocument(documentMetadata)).thenReturn(false);
//        control.add(documentMetadata);
//        control.delete(documentMetadata.getId());
//        Mockito.verify(mockFacade).getById(documentMetadata.getId());
//        Mockito.verify(mockFacade).delete(documentMetadata.getId());
//        assertEquals(ResponseEntity.badRequest().build(), control.delete(documentMetadata.getId()));
//    }
//    @Test
//    void getAll() {
//        List<DocumentMetadata> testList = new ArrayList<>();
//        testList.add(documentMetadata);
//        testList.add(documentMetadata2);
//        when(mockFacade.getAll()).thenReturn(testList);
//        assertEquals(testList, control.getAll().getBody());
//        Mockito.verify(mockFacade).getAll();
//    }

    @AfterEach
    public void tearDown() {
        Mockito.reset(mockFacade);
    }
}

//
////@WebMvcTest(DocumentController.class)
////@WithMockUser
////@AutoConfigureMockMvc(addFilters = false)
//@SpringBootTest
//@ExtendWith(SpringExtension.class)
//@AutoConfigureMockMvc
//class DocumentControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
////    @MockBean //will need a different option at some point since this is marked as deprecated
////    private FileFacade facade;
//
//    @Autowired
//    private DocumentFacade facade;
//
//    @Autowired
//    private Workflow workflow;
//
//    @Autowired
//    private UserService userService;
//
//    private DocumentMetadata documentMetadata;
//    private DocumentMetadata documentMetadata2;
//    private DocumentMetadataDTO documentMetadataDTO;
//
//    @TestConfiguration
//    static class MockConfig {
//        @Bean
//        public DocumentFacade documentFacade() {
//            return mock(DocumentFacade.class);
//        }
//
//        @Bean
//        public Workflow workflow() {
//            return mock(Workflow.class);
//        }
//
//        @Bean
//        public UserService userService() {
//            return mock(UserService.class);
//        }
//    }
//        @BeforeEach
//    void setup(){
//        documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
//                "application/pdf",
//                "pdf",
//                102400,
//                "/uploads/documents/DocuIntelligence.pdf");
//        documentMetadata2 = new DocumentMetadata("DocuIntelligence.docx",
//                "application/docx",
//                "docx",
//                204800,
//                "/uploads/documents/DocuIntelligence.docx");
//        documentMetadataDTO = new DocumentMetadataDTO(documentMetadata, "OK");
//    }
//
////    @Test
////    void getByPath() throws IOException {
////        when(facade.saveFile(Mockito.any())).thenReturn(documentMetadataDTO);
////        String path = "/api/documents/upload/DocuIntelligence.pdf";
////
////        MvcResult result = mockMvc.perform(post(path).param("document"))
////
////                .andReturn();
////
////
////
////        when(facade.detectFile(path)).thenReturn(documentMetadataDTO);
////        assertEquals(ResponseEntity.ok(documentMetadata),control.getByPath(path));
////        verify(facade).detectFile(path);
////    }
//
////    @Test
////    void nullGetById() {
////        when(facade.post(Mockito.any())).thenReturn(documentMetadata);
////        control.add(documentMetadata);
////        when(facade.getById(documentMetadata.getId())).thenReturn(null);
////        assertEquals(ResponseEntity.badRequest().build(),control.getById(documentMetadata.getId()));
////    }
////
////    @Test
////    void addDocument() {
////        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
////        when(facade.saveFile(Mockito.any())).thenReturn(documentMetadata);
////        control.add(documentMetadata);
////        Mockito.verify(facade).post(documentMetadata);
////    }
////
////    @Test
////    void update() {
////        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
////        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
////        when(facade.update(documentMetadata.getId(), documentMetadata)).thenReturn(true);
////        control.add(documentMetadata);
////        documentMetadata.setSize(204800);
////        control.update(documentMetadata.getId(), documentMetadata);
////        Mockito.verify(facade).update(documentMetadata.getId(), documentMetadata);
////    }
////
////    @Test
////    void notUpdate() {
////        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
////        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
////        when(facade.update(documentMetadata.getId(), documentMetadata)).thenReturn(false);
////        control.add(documentMetadata);
////        documentMetadata.setSize(204800);
////        control.update(documentMetadata.getId(), documentMetadata);
////        Mockito.verify(facade).update(documentMetadata.getId(), documentMetadata);
////        assertEquals(ResponseEntity.notFound().build(), control.update(documentMetadata.getId(), documentMetadata));
////    }
////
////    @Test
////    void nullUpdate() {
////        when(facade.isValidDocument(documentMetadata)).thenReturn(false);
////        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
////        control.add(documentMetadata);
////        documentMetadata.setSize(204800);
////        control.update(documentMetadata.getId(), documentMetadata);
////        Mockito.verify(facade, never()).update(documentMetadata.getId(), documentMetadata);
////        assertEquals(ResponseEntity.badRequest().build(), control.update(documentMetadata.getId(), documentMetadata));
////    }
////
////    @Test
////    void delete() {
////        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
////        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
////        when(facade.delete(documentMetadata.getId())).thenReturn(true);
////        control.add(documentMetadata);
////        control.delete(documentMetadata.getId());
////        Mockito.verify(facade).delete(documentMetadata.getId());
////    }
////    @Test
////    void nullDelete() {
////        when(facade.getById(documentMetadata.getId())).thenReturn(null);
////        when(facade.isValidDocument(documentMetadata)).thenReturn(true);
////        control.add(documentMetadata);
////        control.delete(documentMetadata.getId());
////        Mockito.verify(facade).getById(documentMetadata.getId());
////        Mockito.verify(facade, never()).delete(documentMetadata.getId());
////        assertEquals(ResponseEntity.notFound().build(), control.delete(documentMetadata.getId()));
////    }
////    @Test
////    void notDelete() {
////        when(facade.getById(documentMetadata.getId())).thenReturn(documentMetadata);
////        when(facade.isValidDocument(documentMetadata)).thenReturn(false);
////        control.add(documentMetadata);
////        control.delete(documentMetadata.getId());
////        Mockito.verify(facade).getById(documentMetadata.getId());
////        Mockito.verify(facade).delete(documentMetadata.getId());
////        assertEquals(ResponseEntity.badRequest().build(), control.delete(documentMetadata.getId()));
////    }
////    @Test
////    void getAll() {
////        List<DocumentMetadata> testList = new ArrayList<>();
////        testList.add(documentMetadata);
////        testList.add(documentMetadata2);
////        when(facade.getAll()).thenReturn(testList);
////        assertEquals(testList, control.getAll().getBody());
////        Mockito.verify(facade).getAll();
////    }
////
////    @AfterEach
////    public void tearDown() {
////        Mockito.reset(facade);
////    }
////
//    @WithMockUser
//    @Test
//    void testDetectEndpointReturnsMetadata() throws Exception {
//        DocumentMetadataDTO response = new DocumentMetadataDTO();
//        DocumentMetadata docu = new DocumentMetadata();
//        docu.setFilename("test.txt");
//        docu.setMimeType("text/plain");
//        response.setDocumentMetadata(docu);
//        response.setStatus("success");
//
//        when(facade.detectFile("uploads/test.txt")).thenReturn(response);
//
//        mockMvc.perform(get("/api/documents/detect")
//                        .param("documentname", "test.txt"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.documentname").value("test.txt"))
//                .andExpect(jsonPath("$.mimeType").value("text/plain"));
//    }
//}
