package com.doc.docusense.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @InjectMocks
    private DocumentService fileTypeService;

//    @Mock
//    private FileDetector fileTypeDetector;

//    @Test
//    void testDetectMetadataSuccess() throws IOException {
//        String path = "test-files/test.txt";
//        FileMetadataResponse mockResponse = new FileMetadataResponse();
//        mockResponse.setMimeType("text/plain");
//        mockResponse.setFilename("test.txt");
////        mockResponse.setSize(1024);
//        mockResponse.setExtension("txt");
//        mockResponse.setStatus("success");
//
//        // Simulate the utility behavior
//        when(fileTypeDetector.probeMimeType(path)).thenReturn("text/plain");
//
//        FileMetadataResponse result = fileTypeService.detect(path);
//
//        assertEquals("test.txt", result.getFilename());
//        assertEquals("text/plain", result.getMimeType());
//        assertEquals("success", result.getStatus());
//    }

//    @Test
//    void testDetectMetadataSuccess() throws IOException {
//        Path tempFile = Files.createTempFile("test", ".txt");
//        Files.writeString(tempFile, "Sample content");
//
//        DocumentMetadataDTO result = fileTypeService.detect(tempFile.toString());
//
//        assertEquals(tempFile.getFileName().toString(), result.getDocumentMetadata().getFilename());
//        assertEquals("text/plain", result.getDocumentMetadata().getMimeType());
//        assertEquals("success", result.getStatus());
//
//        Files.deleteIfExists(tempFile);

//    }
//    private DocumentMetadata documentMetadata;
//
//    @BeforeEach
//    void setup(){
//        documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
//                "application/pdf",
//                "pdf",
//                102400,
//                "/uploads/documents/DocuIntelligence.pdf");
//    }
//
//    @Test
//    void getById() {
//        when(repo.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        assertEquals(mockService.getById(documentMetadata.getId()), documentMetadata);
//    }
//
//    @Test
//    void post() {
//        when(repo.save(Mockito.any())).thenReturn(documentMetadata);
//        when(repo.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        mockService.post(documentMetadata);
//        Mockito.verify(repo).save(documentMetadata);
//        Mockito.verify(repo).getById(documentMetadata.getId());
//    }
//
//    @Test
//    void update() {
//        when(repo.save(documentMetadata)).thenReturn(documentMetadata);
//        when(repo.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        mockService.post(documentMetadata);
//        when(repo.existsById(documentMetadata.getId())).thenReturn(true);
//        documentMetadata.setSize(204800);
//        when(repo.existsById(documentMetadata.getId())).thenReturn(true);
//        when(repo.update(documentMetadata.getId(), documentMetadata)).thenReturn(true);
//        mockService.update(documentMetadata.getId(), documentMetadata);
//        Mockito.verify(repo, atLeastOnce()).save(documentMetadata);
//        Mockito.verify(repo).existsById(documentMetadata.getId());
//        assertTrue(mockService.update(documentMetadata.getId(), documentMetadata));
//    }
//
//    @Test
//    void notExistForUpdate() {
//        when(repo.existsById((long) 0)).thenReturn(false);
//        mockService.update(0, documentMetadata);
//        Mockito.verify(repo).existsById((long) 0);
//        Mockito.verify(repo, never()).update((long) 0, documentMetadata);
//    }
//
//    @Test
//    void delete() {
//        when(repo.existsById((long) 0)).thenReturn(true);
//        when(repo.deleteById((long) 0)).thenReturn(true);
//        assertTrue(mockService.delete(0));
//        Mockito.verify(repo).existsById((long) 0);
//        Mockito.verify(repo).deleteById((long) 0);
//    }
//
//    @Test
//    void notExistForDelete() {
//        when(repo.existsById((long) 0)).thenReturn(false);
//        mockService.delete((long) 0);
//        Mockito.verify(repo).existsById((long) 0);
//        Mockito.verify(repo, never()).deleteById((long) 0);
//    }
//
//    @Test
//    void getAll() {
//        when(repo.save(documentMetadata)).thenReturn(documentMetadata);
//        when(repo.getById(documentMetadata.getId())).thenReturn(documentMetadata);
//        mockService.post(documentMetadata);
//        List<DocumentMetadata> documents = new ArrayList<>();
//        documents.add(documentMetadata);
//        when(repo.findAll()).thenReturn(documents);
//        mockService.getAll();
//        Mockito.verify(repo).findAll();
//    }
//
//    @Test
//    void isValidDocument() {
//        assertTrue(mockService.isValidDocument(documentMetadata));
//    }
//
//    @Test
//    void isNotValidDocument() {
//        assertFalse(mockService.isValidDocument(null));
//    }
//
//    @Test
//    void testDetectMetadataSuccess() throws IOException {
//        Path tempFile = Files.createTempFile("test", ".txt");
//        Files.writeString(tempFile, "Sample content");
//
//        DocumentMetadataResponse result = fileTypeService.detect(tempFile.toString());
//
//        assertEquals(tempFile.getFileName().toString(), result.getDocumentname());
//        assertEquals("text/plain", result.getMimeType());
//        assertEquals("success", result.getStatus());
//
//        Files.deleteIfExists(tempFile);
//    }

}
