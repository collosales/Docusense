package com.doc.docusense.service;

import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.repos.DocumentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {
    @Mock
    private DocumentRepository docuRepo;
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

    @Test
    void testDetectMetadataSuccess() throws IOException {
        Path tempFile = Files.createTempFile("test", ".txt");
        Files.writeString(tempFile, "Sample content");

        DocumentMetadataDTO result = fileTypeService.detect(tempFile.toString());

        assertEquals(tempFile.getFileName().toString(), result.getDocumentMetadata().getFilename());
        assertEquals("text/plain", result.getDocumentMetadata().getMimeType());
        assertEquals("success", result.getStatus());

        Files.deleteIfExists(tempFile);
    }

}
