package com.doc.docusense.service;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.DocumentVersion;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.DocumentVersionRepository;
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
import java.nio.file.Paths;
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
    private DocumentVersionRepository versionRepository;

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
    void detectFileTransferFails() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("DocuIntelligence.pdf");
        when(file.getSize()).thenReturn(102400L);
        when(file.getContentType()).thenReturn("application/pdf");

        // Mock the repository to return a saved entity with ID
        DocumentMetadata mockSavedMetadata = new DocumentMetadata();
        mockSavedMetadata.setId(123L);
        mockSavedMetadata.setFilename("DocuIntelligence.pdf");
        mockSavedMetadata.setSize(102400L);
        mockSavedMetadata.setExtension("pdf");
        mockSavedMetadata.setMimeType("application/pdf");
        mockSavedMetadata.setUploader(user);

        when(documentRepository.save(any(DocumentMetadata.class))).thenReturn(mockSavedMetadata);

        try (MockedStatic<Files> filesMock = mockStatic(Files.class);
             MockedStatic<Paths> pathsMock = mockStatic(Paths.class)) {

            Path mockDir = mock(Path.class);
            Path mockPath = mock(Path.class);

            pathsMock.when(() -> Paths.get("uploads", "123")).thenReturn(mockDir);
            when(mockDir.resolve("DocuIntelligence.pdf")).thenReturn(mockPath);

            filesMock.when(() -> Files.createDirectories(mockDir)).thenReturn(mockDir);
            filesMock.when(() -> Files.exists(mockPath)).thenReturn(false); // File doesn't exist after transfer

            DocumentMetadataDTO result = documentService.detect(file, user);

            assertEquals("error: file could not be saved", result.getStatus());
            verify(documentRepository, times(1)).save(any(DocumentMetadata.class)); // Only initial save
            verify(versionRepository, never()).save(any(DocumentVersion.class));
        }
    }

    @Test
    void detect() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("DocuIntelligence.pdf");
        when(file.getSize()).thenReturn(102400L);
        when(file.getContentType()).thenReturn("application/pdf");

        // Mock the repository to return a saved entity with ID
        DocumentMetadata mockSavedMetadata = new DocumentMetadata();
        mockSavedMetadata.setId(123L);
        mockSavedMetadata.setFilename("DocuIntelligence.pdf");
        mockSavedMetadata.setSize(102400L);
        mockSavedMetadata.setExtension("pdf");
        mockSavedMetadata.setMimeType("application/pdf");
        mockSavedMetadata.setUploader(user);
        mockSavedMetadata.setPath("uploads/123/DocuIntelligence.pdf");

        when(documentRepository.save(any(DocumentMetadata.class))).thenReturn(mockSavedMetadata);
        when(versionRepository.save(any(DocumentVersion.class))).thenReturn(new DocumentVersion());

        try (MockedStatic<Files> filesMock = mockStatic(Files.class);
             MockedStatic<Paths> pathsMock = mockStatic(Paths.class)) {

            Path mockDir = mock(Path.class);
            Path mockPath = mock(Path.class);

            pathsMock.when(() -> Paths.get("uploads", "123")).thenReturn(mockDir);
            pathsMock.when(() -> Paths.get("uploads", "123", "DocuIntelligence.pdf")).thenReturn(mockPath);
            when(mockDir.resolve("DocuIntelligence.pdf")).thenReturn(mockPath);
            when(mockPath.toString()).thenReturn("uploads/123/DocuIntelligence.pdf");

            filesMock.when(() -> Files.createDirectories(mockDir)).thenReturn(mockDir);
            filesMock.when(() -> Files.exists(mockPath)).thenReturn(true);
            filesMock.when(() -> Files.size(mockPath)).thenReturn(102400L);
            filesMock.when(() -> Files.readAllBytes(mockPath)).thenReturn(new byte[]{1, 2, 3});

            DocumentMetadataDTO result = documentService.detect(file, user);

            assertEquals("success", result.getStatus());
            assertNotNull(result.getDocumentMetadata());
            assertEquals("DocuIntelligence.pdf", result.getDocumentMetadata().getFilename());
            assertEquals(102400L, result.getDocumentMetadata().getSize());
            assertTrue(result.getDocumentMetadata().getPath().contains("uploads/123/DocuIntelligence.pdf"));
            assertEquals("application/pdf", result.getDocumentMetadata().getMimeType());
            assertEquals("pdf", result.getDocumentMetadata().getExtension());
            assertEquals(user, result.getDocumentMetadata().getUploader());

            verify(documentRepository, times(2)).save(any(DocumentMetadata.class)); // Initial save + path update
            verify(versionRepository, times(1)).save(any(DocumentVersion.class));
        }
    }

    @Test
    void detectNullMime() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("DocuIntelligence.pdf");
        when(file.getSize()).thenReturn(102400L);
        when(file.getContentType()).thenReturn(null); // Null MIME type

        // Mock the repository to return a saved entity with ID
        DocumentMetadata mockSavedMetadata = new DocumentMetadata();
        mockSavedMetadata.setId(123L);
        mockSavedMetadata.setFilename("DocuIntelligence.pdf");
        mockSavedMetadata.setSize(102400L);
        mockSavedMetadata.setExtension("pdf");
        mockSavedMetadata.setMimeType("unknown");
        mockSavedMetadata.setUploader(user);
        mockSavedMetadata.setPath("uploads/123/DocuIntelligence.pdf");

        when(documentRepository.save(any(DocumentMetadata.class))).thenReturn(mockSavedMetadata);
        when(versionRepository.save(any(DocumentVersion.class))).thenReturn(new DocumentVersion());

        try (MockedStatic<Files> filesMock = mockStatic(Files.class);
             MockedStatic<Paths> pathsMock = mockStatic(Paths.class)) {

            Path mockDir = mock(Path.class);
            Path mockPath = mock(Path.class);

            pathsMock.when(() -> Paths.get("uploads", "123")).thenReturn(mockDir);
            pathsMock.when(() -> Paths.get("uploads", "123", "DocuIntelligence.pdf")).thenReturn(mockPath);
            when(mockDir.resolve("DocuIntelligence.pdf")).thenReturn(mockPath);
            when(mockPath.toString()).thenReturn("uploads/123/DocuIntelligence.pdf");

            filesMock.when(() -> Files.createDirectories(mockDir)).thenReturn(mockDir);
            filesMock.when(() -> Files.exists(mockPath)).thenReturn(true);
            filesMock.when(() -> Files.size(mockPath)).thenReturn(102400L);
            filesMock.when(() -> Files.readAllBytes(mockPath)).thenReturn(new byte[]{1, 2, 3});

            DocumentMetadataDTO result = documentService.detect(file, user);

            assertEquals("success", result.getStatus());
            assertNotNull(result.getDocumentMetadata());
            assertEquals("DocuIntelligence.pdf", result.getDocumentMetadata().getFilename());
            assertEquals(102400L, result.getDocumentMetadata().getSize());
            assertTrue(result.getDocumentMetadata().getPath().contains("uploads/123/DocuIntelligence.pdf"));
            assertEquals("unknown", result.getDocumentMetadata().getMimeType());
            assertEquals("pdf", result.getDocumentMetadata().getExtension());
            assertEquals(user, result.getDocumentMetadata().getUploader());

            verify(documentRepository, times(2)).save(any(DocumentMetadata.class));
            verify(versionRepository, times(1)).save(any(DocumentVersion.class));
        }
    }

    @Test
    void detectException() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("DocuIntelligence.pdf");
        when(file.getSize()).thenReturn(102400L);
        when(file.getContentType()).thenReturn("application/pdf");

        // Mock the repository to return a saved entity with ID
        DocumentMetadata mockSavedMetadata = new DocumentMetadata();
        mockSavedMetadata.setId(123L);
        when(documentRepository.save(any(DocumentMetadata.class))).thenReturn(mockSavedMetadata);

        try (MockedStatic<Files> filesMock = mockStatic(Files.class);
             MockedStatic<Paths> pathsMock = mockStatic(Paths.class)) {

            Path mockDir = mock(Path.class);
            Path mockPath = mock(Path.class);
            Path mockRelativePath = mock(Path.class);

            // Mock all Paths.get calls
            pathsMock.when(() -> Paths.get("uploads", "123")).thenReturn(mockDir);
            pathsMock.when(() -> Paths.get("uploads", "123", "DocuIntelligence.pdf")).thenReturn(mockRelativePath);
            when(mockDir.resolve("DocuIntelligence.pdf")).thenReturn(mockPath);
            when(mockRelativePath.toString()).thenReturn("uploads/123/DocuIntelligence.pdf");

            filesMock.when(() -> Files.createDirectories(mockDir)).thenReturn(mockDir);
            filesMock.when(() -> Files.exists(mockPath)).thenReturn(true);
            filesMock.when(() -> Files.size(mockPath)).thenThrow(new IOException("IO failure"));

            DocumentMetadataDTO result = documentService.detect(file, user);

            assertTrue(result.getStatus().startsWith("error:"));
            assertTrue(result.getStatus().contains("IO failure"));
            verify(documentRepository, times(1)).save(any(DocumentMetadata.class)); // Only initial save before exception
            verify(versionRepository, never()).save(any(DocumentVersion.class));
        }
    }

    @Test
    void detectDatabaseException() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("DocuIntelligence.pdf");
        when(file.getSize()).thenReturn(102400L);
        when(file.getContentType()).thenReturn("application/pdf");

        // Mock repository to throw database exception
        when(documentRepository.save(any(DocumentMetadata.class))).thenThrow(new RuntimeException("Database connection failed"));

        DocumentMetadataDTO result = documentService.detect(file, user);

        assertTrue(result.getStatus().startsWith("error: database operation failed"));
        assertTrue(result.getStatus().contains("Database connection failed"));
        verify(documentRepository, times(1)).save(any(DocumentMetadata.class));
        verify(versionRepository, never()).save(any(DocumentVersion.class));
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
        assertTrue(documentService.deleteById(0));
        verify(documentRepository, times(1)).existsById((long) 0);
    }

    @Test
    void notExistForDelete() {
        when(documentRepository.existsById((long) 0)).thenReturn(false);
        assertFalse(documentService.deleteById(0));
        verify(documentRepository, times(1)).existsById((long) 0);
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
