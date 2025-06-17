package com.doc.docusense.service;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.util.DocumentDetector;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @InjectMocks
    private DocumentService documentService;
    @Mock
    private DocumentRepository documentRepository;
    @Mock
    private DocumentDetector documentDetector;

    private DocumentMetadata documentMetadata;
    private DocumentMetadata documentMetadata2;
    private DocumentMetadataDTO documentMetadataDTO;
    private User user;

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
        documentMetadataDTO = new DocumentMetadataDTO(documentMetadata, "OK");
    }

    @Test
    void save() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("DocuIntelligence.pdf");
        String resultPath = documentService.save(file);
        Path expectedPath = Path.of(resultPath);
        assertTrue(expectedPath.toString().contains("DocuIntelligence.pdf"));
        Files.deleteIfExists(expectedPath);
    }

    @Test
    void detectFileNot() {
        String path = "uploads/no.pdf";

        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.exists(Path.of(path))).thenReturn(false);
            DocumentMetadataDTO result = documentService.detect(path, user);
            assertEquals("error: file not found", result.getStatus());
            assertNull(result.getDocumentMetadata());
            verify(documentRepository, never()).save(any());
        }
    }

    @Test
    void detect() {
        String strPath = "uploads/DocuIntelligence.pdf";
        Path path = Path.of(strPath);

        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.exists(path)).thenReturn(true);
            filesMock.when(() -> Files.size(path)).thenReturn((long) 1024);
            filesMock.when(() -> Files.probeContentType(path)).thenReturn("application/pdf");
            when(documentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            DocumentMetadataDTO result = documentService.detect(strPath, user);

            assertEquals("success", result.getStatus());
            assertNotNull(result.getDocumentMetadata());
            assertEquals("DocuIntelligence.pdf", result.getDocumentMetadata().getFilename());
            assertEquals(1024, result.getDocumentMetadata().getSize());
            assertEquals(strPath, result.getDocumentMetadata().getPath());
            assertEquals("application/pdf", result.getDocumentMetadata().getMimeType());
            verify(documentRepository, times(1)).save(any(DocumentMetadata.class));
        }
    }

    @Test
    void detectNullMime() {
        String strPath = "uploads/DocuIntelligence.pdf";
        Path path = Path.of(strPath);

        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.exists(path)).thenReturn(true);
            filesMock.when(() -> Files.size(path)).thenReturn((long) 1024);
            filesMock.when(() -> Files.probeContentType(path)).thenReturn(null);
            when(documentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            DocumentMetadataDTO result = documentService.detect(strPath, user);

            assertEquals("success", result.getStatus());
            assertNotNull(result.getDocumentMetadata());
            assertEquals("DocuIntelligence.pdf", result.getDocumentMetadata().getFilename());
            assertEquals(1024, result.getDocumentMetadata().getSize());
            assertEquals(strPath, result.getDocumentMetadata().getPath());
            assertEquals("unknown", result.getDocumentMetadata().getMimeType());
            verify(documentRepository, times(1)).save(any(DocumentMetadata.class));
        }
    }

    @Test
    void detectException() {
        String strPath = "uploads/DocuIntelligence.pdf";
        Path path = Path.of(strPath);

        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.exists(path)).thenReturn(true);
            filesMock.when(() -> Files.size(path)).thenThrow(new IOException("IO failure"));

            DocumentMetadataDTO result = documentService.detect(strPath, user);

            assertTrue(result.getStatus().startsWith("error:"));
            assertTrue(result.getStatus().contains("IO failure"));
            verify(documentRepository, never()).save(any());
        }
    }

    @Test
    void getById() {
        when(documentRepository.getDocumentMetadataById(0)).thenReturn(Optional.of(documentMetadata));
        assertEquals(Optional.of(documentMetadata), documentService.getById(documentMetadata.getId()));
        verify(documentRepository, times(1)).getDocumentMetadataById(0);
    }

    @Test
    void delete() {
        when(documentRepository.existsById((long) 0)).thenReturn(true);
        when(documentRepository.deleteById(0)).thenReturn(true);
        assertTrue(documentService.deleteById(0));
        verify(documentRepository, times(1)).existsById((long) 0);
        verify(documentRepository, times(1)).deleteById( 0);
    }

    @Test
    void notExistForDelete() {
        when(documentRepository.existsById((long) 0)).thenReturn(false);
        assertFalse(documentService.deleteById(0));
        verify(documentRepository, times(1)).existsById((long) 0);
        verify(documentRepository, never()).deleteById( 0);
    }

    @Test
    void getAll() {
        List<DocumentMetadata> documents = new ArrayList<>();
        documents.add(documentMetadata);
        documents.add(documentMetadata2);
        when(documentRepository.findAll()).thenReturn(documents);
        assertEquals(documents, documentService.getAll());
        verify(documentRepository, times(1)).findAll();
    }

    @Test
    void findByFileNameKeyword() {
        String keyword = "DocuIntelligence.pdf";
        List<DocumentMetadata> documents = new ArrayList<>();
        documents.add(documentMetadata);
        when(documentRepository.findByFilenameContains(keyword)).thenReturn(documents);
        assertEquals(documents, documentService.findByFileNameKeyword(keyword));
        verify(documentRepository, times(1)).findByFilenameContains(keyword);
    }

    @Test
    void getDocumentsByUserUserDocuments() {
        String email = "harshm1624@gmail.com";
        List<DocumentMetadata> documents = new ArrayList<>();
        documents.add(documentMetadata);
        when(documentRepository.findDocumentsByUserEmail(email)).thenReturn(documents);
        assertEquals(documents, documentService.getDocumentsByUser(email));
        verify(documentRepository, times(1)).findDocumentsByUserEmail(email);
    }

    @Test
    void getDocumentsByExtensionDocuments() {
        String extension = "pdf";
        List<DocumentMetadata> documents = new ArrayList<>();
        documents.add(documentMetadata);
        when(documentRepository.findDocumentMetadataByExtensionContaining(extension)).thenReturn(documents);
        assertEquals(documents, documentService.getDocumentsByExtension(extension));
        verify(documentRepository, times(1)).findDocumentMetadataByExtensionContaining(extension);
    }

    @Test
    void updateMetadata() {
        when(documentRepository.save(documentMetadata)).thenReturn(documentMetadata);
        documentService.updateMetadata(documentMetadata);
        verify(documentRepository).save(documentMetadata);
    }

    @Test
    void getByPath() throws NoSuchFileException {
        try (MockedStatic<Files> mockedStatic = Mockito.mockStatic(Files.class)) {
            String filePath = "filepath";
            mockedStatic.when(() -> Files.exists(Mockito.any()))
                    .thenReturn(true);
            when(documentRepository.getDocumentMetadataByPath(filePath)).thenReturn(Optional.of(documentMetadata));
            assertEquals(documentMetadata, documentService.getByPath(filePath));
            verify(documentRepository, times(1)).getDocumentMetadataByPath(filePath);
        }
    }

    @Test
    void getByPathExceptionPath() {
        try (MockedStatic<Files> mockedStatic = Mockito.mockStatic(Files.class)) {
            String filePath = "filepath";
            mockedStatic.when(() -> Files.exists(Mockito.any()))
                    .thenReturn(false);
            assertThrows(NoSuchFileException.class, () -> {
                documentService.getByPath(filePath);
            });
            verify(documentRepository, never()).getDocumentMetadataByPath(filePath);
        }
    }

    @Test
    void getByPathExceptionDocu() {
        try (MockedStatic<Files> mockedStatic = Mockito.mockStatic(Files.class)) {
            String filePath = "filepath";
            mockedStatic.when(() -> Files.exists(Mockito.any()))
                    .thenReturn(true);
            when(documentRepository.getDocumentMetadataByPath(filePath)).thenReturn(Optional.empty());
            assertThrows(NoSuchFileException.class, () -> {
                documentService.getByPath(filePath);
            });
            verify(documentRepository, times(1)).getDocumentMetadataByPath(filePath);
        }
    }

    @AfterEach
    public void tearDown() {
        Mockito.reset(documentRepository);
    }

}
