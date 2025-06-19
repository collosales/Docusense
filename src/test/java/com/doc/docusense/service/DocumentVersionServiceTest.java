package com.doc.docusense.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.doc.docusense.commons.DiffType;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.DocumentVersion;
import com.doc.docusense.commons.DocumentVersionDiff;
import com.doc.docusense.commons.User;
import com.doc.docusense.repos.DocumentVersionDiffRepository;
import com.doc.docusense.repos.DocumentVersionRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class DocumentVersionServiceTest {

    @Mock
    private DocumentVersionRepository versionRepository;

    @Mock
    private DocumentVersionDiffRepository diffRepository;

    @Mock
    private DocumentService documentService;

    @InjectMocks
    private DocumentVersionService documentVersionService;

    // Mock Objects
    private DocumentMetadata mockDocument;
    private User mockUser;
    private MultipartFile mockFile;
    private byte[] fileContent;
    private String calculatedChecksum; // Will be properly calculated based on fileContent

    private String uploadDirPath;

    @BeforeEach
    void setUp() throws IOException, NoSuchAlgorithmException {
        // Initialize mock objects
        mockDocument = new DocumentMetadata();
        mockDocument.setId(1L);
        mockDocument.setFilename("test_doc.pdf");
        mockDocument.setMimeType("application/pdf");
        mockDocument.setSize(100L);
        mockDocument.setPath("/initial/path/test_doc.pdf");
        mockDocument.setExtension("pdf");

        mockUser = new User();
        mockUser.setId(101L);
        mockUser.setEmail("testuser@example.com"); // Using email as username for consistency with User class

        mockFile = mock(MultipartFile.class);
        fileContent = "This is some test content for the file.".getBytes();

        // Mark these stubbings as lenient as they might not be used in every single test.
        lenient().when(mockFile.getBytes()).thenReturn(fileContent);
        lenient().when(mockFile.getOriginalFilename()).thenReturn("test_doc.pdf");
        lenient().when(mockFile.getSize()).thenReturn((long) fileContent.length);
        lenient().when(mockFile.getContentType()).thenReturn("application/pdf");
//        lenient().when(mockFile.isEmpty()).thenReturn(false);

        uploadDirPath = "uploads/" + mockDocument.getId(); // Dynamic path based on doc ID

        // Calculate the actual SHA-256 checksum for the fileContent
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(fileContent);
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        calculatedChecksum = hexString.toString();

        // Default behavior for documentService.getById
        lenient().when(documentService.getById(anyLong())).thenReturn(Optional.of(mockDocument));

        // Default behavior for versionRepository.save
        lenient().when(versionRepository.save(any(DocumentVersion.class))).thenAnswer(invocation -> {
            DocumentVersion dv = invocation.getArgument(0);
            if (dv.getId() == null) {
                dv.setId(2L); // Simulate ID generation for new versions
            }
            if (dv.getCreatedAt() == null) {
                dv.setCreatedAt(LocalDateTime.now()); // Simulate creation timestamp
            }
            return dv;
        });

        // CORRECTED: documentService.updateMetadata is void, so use doNothing() if you need to mock it
        lenient().doNothing().when(documentService).updateMetadata(any(DocumentMetadata.class));
    }


    // --- createNewVersion tests ---

    @Test
    void createNewVersion_success_firstVersion() throws IOException {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(Paths.get(uploadDirPath));
            mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(true);
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(false); // Default for non-revert
            mockedFiles.when(() -> Files.probeContentType(any(Path.class))).thenReturn("application/pdf");
            mockedFiles.when(() -> Files.size(any(Path.class)))
                .thenReturn((long) fileContent.length); // For `detect` if called

            doNothing().when(mockFile).transferTo(any(Path.class));

            // No current version initially
            when(versionRepository.findByDocumentAndIsCurrentVersionTrue(any(DocumentMetadata.class)))
                .thenReturn(Optional.empty());
            when(versionRepository.findMaxVersionNumber(any(DocumentMetadata.class))).thenReturn(Optional.of(0));
            when(versionRepository.findByChecksum(anyString())).thenReturn(Optional.empty());


            DocumentVersion newVersion = documentVersionService.createNewVersion(
                mockDocument.getId(), mockFile, mockUser, "Initial commit");

            assertNotNull(newVersion);
            assertEquals(1, newVersion.getVersionNumber());
            assertEquals(mockDocument, newVersion.getDocument());
            assertEquals(fileContent.length, newVersion.getFileSize());
            assertEquals(mockUser, newVersion.getCreatedBy());
            assertEquals("Initial commit", newVersion.getVersionComment());
            assertTrue(newVersion.getIsCurrentVersion());
            assertEquals("application/pdf", newVersion.getMimeType());
            assertEquals("test_doc.pdf", newVersion.getOriginalFilename());
            assertEquals(Paths.get(uploadDirPath, "test_doc.pdf").toString(),
                newVersion.getFilePath()); // Ensure correct path construction
            assertEquals(calculatedChecksum, newVersion.getChecksum()); // Now this should match!

            verify(documentService, times(1)).getById(mockDocument.getId());
            verify(versionRepository, times(1)).findByChecksum(calculatedChecksum); // Exact checksum
            verify(versionRepository, times(1)).findByDocumentAndIsCurrentVersionTrue(mockDocument);
            verify(versionRepository, times(1)).findMaxVersionNumber(mockDocument);
            verify(versionRepository, times(1)).save(any(DocumentVersion.class));
            verify(documentService, times(1)).updateMetadata(mockDocument);
            verify(diffRepository, never()).save(any(DocumentVersionDiff.class)); // No diff for first version
            mockedFiles.verify(() -> Files.createDirectories(Paths.get(uploadDirPath)), times(1));
            verify(mockFile, never()).transferTo(Paths.get(uploadDirPath, "test_doc (1).pdf"));
        }
    }

    @Test
    void createNewVersion_success_subsequentVersion() throws IOException {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(Paths.get(uploadDirPath));
            mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(true);
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(false);
            mockedFiles.when(() -> Files.probeContentType(any(Path.class))).thenReturn("application/pdf");
            mockedFiles.when(() -> Files.size(any(Path.class))).thenReturn((long) fileContent.length);

            doNothing().when(mockFile).transferTo(any(Path.class));

            DocumentVersion oldVersion = new DocumentVersion(
                mockDocument, 1, "/path/to/old.pdf", 500L, mockUser, "Old version");
            oldVersion.setId(1L);
            oldVersion.setIsCurrentVersion(true);
            oldVersion.setMimeType("application/pdf");
            oldVersion.setChecksum("oldchecksum"); // Ensure different from new file

            when(versionRepository.findByDocumentAndIsCurrentVersionTrue(any(DocumentMetadata.class)))
                .thenReturn(Optional.of(oldVersion));
            when(versionRepository.findMaxVersionNumber(any(DocumentMetadata.class))).thenReturn(Optional.of(1));
            when(versionRepository.findByChecksum(anyString())).thenReturn(Optional.empty()); // No identical file exists

            DocumentVersion newVersion = documentVersionService.createNewVersion(
                mockDocument.getId(), mockFile, mockUser, "Minor update");

            assertNotNull(newVersion);
            assertEquals(2, newVersion.getVersionNumber());
            assertTrue(newVersion.getIsCurrentVersion());
            assertFalse(oldVersion.getIsCurrentVersion()); // Old version should be marked false

            verify(versionRepository, times(2)).save(any(DocumentVersion.class)); // One for old, one for new
            verify(diffRepository, times(1)).save(any(DocumentVersionDiff.class)); // Diff should be created
            verify(documentService, times(1)).updateMetadata(mockDocument);
        }
    }

    @Test
    void createNewVersion_documentNotFound() {
        when(documentService.getById(anyLong())).thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
            documentVersionService.createNewVersion(1L, mockFile, mockUser, "Comment"));

        assertEquals("Document not found with ID: 1", thrown.getMessage());
        verify(documentService, times(1)).getById(1L);
        verify(versionRepository, never()).save(any(DocumentVersion.class));
    }

    @Test
    void createNewVersion_identicalFileExists() throws IOException {
        // When testing for identical files, we need to control the exact checksum returned
        // to simulate the scenario where an identical file is found.
        String specificIdenticalChecksum = "abababababababababababababababababababababababababababababababab";

        try (MockedStatic<MessageDigest> mockedDigest = mockStatic(MessageDigest.class)) {
            MessageDigest mockMd = mock(MessageDigest.class);
            mockedDigest.when(() -> MessageDigest.getInstance(anyString())).thenReturn(mockMd);
            when(mockMd.digest(any(byte[].class))).thenReturn(new byte[] {
                (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab,
                (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab,
                (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab,
                (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab, (byte) 0xab
            });


            DocumentVersion existingIdenticalVersion = new DocumentVersion();
            existingIdenticalVersion.setChecksum(specificIdenticalChecksum);
            existingIdenticalVersion.setDocument(mockDocument); // Same document
            existingIdenticalVersion.setVersionNumber(5);

            when(versionRepository.findByChecksum(specificIdenticalChecksum)).thenReturn(
                Optional.of(existingIdenticalVersion));

            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
                documentVersionService.createNewVersion(mockDocument.getId(), mockFile, mockUser, "Comment"));

            assertEquals("This file is identical to version 5", thrown.getMessage());
            verify(versionRepository, times(1)).findByChecksum(specificIdenticalChecksum);
            verify(versionRepository, never()).save(any(DocumentVersion.class));
        }
    }

    @Test
    void createNewVersion_identicalFileExists_differentDocument() throws IOException {
        // Test case where identical file exists but belongs to a different document
        String specificIdenticalChecksum = "deadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeefdeadbeef";

        try (MockedStatic<MessageDigest> mockedDigest = mockStatic(MessageDigest.class)) {
            MessageDigest mockMd = mock(MessageDigest.class);
            mockedDigest.when(() -> MessageDigest.getInstance(anyString())).thenReturn(mockMd);
            when(mockMd.digest(any(byte[].class))).thenReturn(new byte[] {
                (byte) 0xde, (byte) 0xad, (byte) 0xbe, (byte) 0xef, (byte) 0xde, (byte) 0xad, (byte) 0xbe, (byte) 0xef,
                (byte) 0xde, (byte) 0xad, (byte) 0xbe, (byte) 0xef, (byte) 0xde, (byte) 0xad, (byte) 0xbe, (byte) 0xef,
                (byte) 0xde, (byte) 0xad, (byte) 0xbe, (byte) 0xef, (byte) 0xde, (byte) 0xad, (byte) 0xbe, (byte) 0xef,
                (byte) 0xde, (byte) 0xad, (byte) 0xbe, (byte) 0xef, (byte) 0xde, (byte) 0xad, (byte) 0xbe, (byte) 0xef
            });

            DocumentMetadata differentDocument = new DocumentMetadata();
            differentDocument.setId(2L);

            DocumentVersion existingIdenticalVersion = new DocumentVersion();
            existingIdenticalVersion.setChecksum(specificIdenticalChecksum);
            existingIdenticalVersion.setDocument(differentDocument); // DIFFERENT document
            existingIdenticalVersion.setVersionNumber(1);

            when(versionRepository.findByChecksum(specificIdenticalChecksum)).thenReturn(
                Optional.of(existingIdenticalVersion));
            when(versionRepository.findMaxVersionNumber(any(DocumentMetadata.class))).thenReturn(
                Optional.of(0)); // Still first version for mockDocument

            // Mock file system for successful save
            try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
                mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(Paths.get(uploadDirPath));
                mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(true);
                mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(false);
                mockedFiles.when(() -> Files.probeContentType(any(Path.class))).thenReturn("application/pdf");
                mockedFiles.when(() -> Files.size(any(Path.class))).thenReturn((long) fileContent.length);
                doNothing().when(mockFile).transferTo(any(Path.class));

                DocumentVersion newVersion = documentVersionService.createNewVersion(
                    mockDocument.getId(), mockFile, mockUser, "Initial commit");

                assertNotNull(newVersion);
                assertEquals(1, newVersion.getVersionNumber()); // Should still create new version
                verify(versionRepository, times(1)).findByChecksum(specificIdenticalChecksum);
                verify(versionRepository, times(1)).save(any(DocumentVersion.class)); // Save should proceed
            }
        }
    }


    @Test
    void createNewVersion_fileTransferIOException() throws IOException {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(Paths.get(uploadDirPath));
            mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(true);
            doThrow(new IOException("Disk full")).when(mockFile).transferTo(any(Path.class));

            IOException thrown = assertThrows(IOException.class, () ->
                documentVersionService.createNewVersion(mockDocument.getId(), mockFile, mockUser, "Comment"));

            assertTrue(thrown.getMessage().contains("Disk full"));
            //verify(mockFile, times(1)).transferTo(any(Path.), any()); // Added any() for consistency with Mockito 5+
            verify(versionRepository, never()).save(any(DocumentVersion.class));
            mockedFiles.verify(() -> Files.createDirectories(any(Path.class)),
                times(1)); // Verify directory creation attempted
        }
    }

    @Test
    void createNewVersion_checksumAlgorithmNotFound() throws IOException {
        try (MockedStatic<MessageDigest> mockedDigest = mockStatic(MessageDigest.class)) {
            mockedDigest.when(() -> MessageDigest.getInstance(anyString()))
                .thenThrow(new NoSuchAlgorithmException("Algorithm not found for test"));

            RuntimeException thrown = assertThrows(RuntimeException.class, () ->
                documentVersionService.createNewVersion(mockDocument.getId(), mockFile, mockUser, "Comment"));

            assertTrue(thrown.getMessage().contains("SHA-256 algorithm not available"));
            assertTrue(thrown.getCause() instanceof NoSuchAlgorithmException);
            verify(versionRepository, never()).save(any(DocumentVersion.class));
            // No file system mocks needed as it fails before that point
        }
    }


    // --- getDocumentVersions tests ---

    @Test
    void getDocumentVersions_success() {
        DocumentVersion v1 = new DocumentVersion();
        v1.setVersionNumber(1);
        DocumentVersion v2 = new DocumentVersion();
        v2.setVersionNumber(2);
        List<DocumentVersion> versions = Arrays.asList(v2, v1); // Descending order

        when(versionRepository.findByDocumentOrderByVersionNumberDesc(mockDocument)).thenReturn(versions);

        List<DocumentVersion> result = documentVersionService.getDocumentVersions(mockDocument.getId());

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(2, result.get(0).getVersionNumber());
        assertEquals(1, result.get(1).getVersionNumber());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentOrderByVersionNumberDesc(mockDocument);
    }

    @Test
    void getDocumentVersions_documentNotFound() {
        when(documentService.getById(anyLong())).thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
            documentVersionService.getDocumentVersions(1L));

        assertEquals("Document not found with ID: 1", thrown.getMessage());
        verify(documentService, times(1)).getById(1L);
        verify(versionRepository, never()).findByDocumentOrderByVersionNumberDesc(any(DocumentMetadata.class));
    }

    @Test
    void getDocumentVersions_noVersions() {
        when(versionRepository.findByDocumentOrderByVersionNumberDesc(mockDocument)).thenReturn(Collections.emptyList());

        List<DocumentVersion> result = documentVersionService.getDocumentVersions(mockDocument.getId());

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentOrderByVersionNumberDesc(mockDocument);
    }

    // --- getSpecificVersion tests ---

    @Test
    void getSpecificVersion_success() {
        DocumentVersion specificVersion = new DocumentVersion();
        specificVersion.setVersionNumber(3);
        specificVersion.setDocument(mockDocument); // Ensure document is set for findByDocumentAndVersionNumber
        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 3))
            .thenReturn(Optional.of(specificVersion));

        Optional<DocumentVersion> result = documentVersionService.getSpecificVersion(mockDocument.getId(), 3);

        assertTrue(result.isPresent());
        assertEquals(3, result.get().getVersionNumber());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentAndVersionNumber(mockDocument, 3);
    }

    @Test
    void getSpecificVersion_documentNotFound() {
        when(documentService.getById(anyLong())).thenReturn(Optional.empty());

        Optional<DocumentVersion> result = documentVersionService.getSpecificVersion(1L, 3);

        assertTrue(result.isEmpty());
        verify(documentService, times(1)).getById(1L);
        verify(versionRepository, never()).findByDocumentAndVersionNumber(any(DocumentMetadata.class), anyInt());
    }

    @Test
    void getSpecificVersion_versionNotFound() {
        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 3))
            .thenReturn(Optional.empty());

        Optional<DocumentVersion> result = documentVersionService.getSpecificVersion(mockDocument.getId(), 3);

        assertTrue(result.isEmpty());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentAndVersionNumber(mockDocument, 3);
    }


    // --- getCurrentVersion tests ---

    @Test
    void getCurrentVersion_success() {
        DocumentVersion currentVersion = new DocumentVersion();
        currentVersion.setVersionNumber(5);
        currentVersion.setIsCurrentVersion(true);
        currentVersion.setDocument(mockDocument); // Ensure document is set for findByDocumentAndIsCurrentVersionTrue
        when(versionRepository.findByDocumentAndIsCurrentVersionTrue(mockDocument))
            .thenReturn(Optional.of(currentVersion));

        Optional<DocumentVersion> result = documentVersionService.getCurrentVersion(mockDocument.getId());

        assertTrue(result.isPresent());
        assertEquals(5, result.get().getVersionNumber());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentAndIsCurrentVersionTrue(mockDocument);
    }

    @Test
    void getCurrentVersion_documentNotFound() {
        when(documentService.getById(anyLong())).thenReturn(Optional.empty());

        Optional<DocumentVersion> result = documentVersionService.getCurrentVersion(1L);

        assertTrue(result.isEmpty());
        verify(documentService, times(1)).getById(1L);
        verify(versionRepository, never()).findByDocumentAndIsCurrentVersionTrue(any(DocumentMetadata.class));
    }

    @Test
    void getCurrentVersion_noCurrentVersionExists() {
        when(versionRepository.findByDocumentAndIsCurrentVersionTrue(mockDocument))
            .thenReturn(Optional.empty());

        Optional<DocumentVersion> result = documentVersionService.getCurrentVersion(mockDocument.getId());

        assertTrue(result.isEmpty());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentAndIsCurrentVersionTrue(mockDocument);
    }


    // --- compareVersions tests ---

    @Test
    void compareVersions_success() {
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setId(10L);
        fromVersion.setVersionNumber(1);
        fromVersion.setFileSize(100L);
        fromVersion.setMimeType("application/pdf");
        fromVersion.setDocument(mockDocument); // Ensure document is set

        DocumentVersion toVersion = new DocumentVersion();
        toVersion.setId(11L);
        toVersion.setVersionNumber(2);
        toVersion.setFileSize(120L);
        toVersion.setMimeType("application/pdf");
        toVersion.setDocument(mockDocument); // Ensure document is set

        DocumentVersionDiff mockDiff = new DocumentVersionDiff();
        mockDiff.setId(1L);
        mockDiff.setFromVersion(fromVersion);
        mockDiff.setToVersion(toVersion);
        mockDiff.setDiffType(DiffType.CONTENT_CHANGE);
        mockDiff.setChangesSummary("Size change +20 bytes");

        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 1))
            .thenReturn(Optional.of(fromVersion));
        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 2))
            .thenReturn(Optional.of(toVersion));
        when(diffRepository.findByFromVersionAndToVersion(fromVersion, toVersion))
            .thenReturn(Optional.of(mockDiff));

        Optional<DocumentVersionDiff> result = documentVersionService.compareVersions(mockDocument.getId(), 1, 2);

        assertTrue(result.isPresent());
        assertEquals(mockDiff, result.get());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentAndVersionNumber(mockDocument, 1);
        verify(versionRepository, times(1)).findByDocumentAndVersionNumber(mockDocument, 2);
        verify(diffRepository, times(1)).findByFromVersionAndToVersion(fromVersion, toVersion);
    }

    @Test
    void compareVersions_documentNotFound() {
        when(documentService.getById(anyLong())).thenReturn(Optional.empty());

        Optional<DocumentVersionDiff> result = documentVersionService.compareVersions(1L, 1, 2);

        assertTrue(result.isEmpty());
        verify(documentService, times(1)).getById(1L);
        verify(versionRepository, never()).findByDocumentAndVersionNumber(any(DocumentMetadata.class), anyInt());
        verify(diffRepository, never()).findByFromVersionAndToVersion(any(), any());
    }


    @Test
    void compareVersions_toVersionNotFound() {
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setVersionNumber(1);
        fromVersion.setDocument(mockDocument);
        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 1))
            .thenReturn(Optional.of(fromVersion));
        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 2))
            .thenReturn(Optional.empty());

        Optional<DocumentVersionDiff> result = documentVersionService.compareVersions(mockDocument.getId(), 1, 2);

        assertTrue(result.isEmpty());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentAndVersionNumber(mockDocument, 1);
        verify(versionRepository, times(1)).findByDocumentAndVersionNumber(mockDocument, 2);
        verify(diffRepository, never()).findByFromVersionAndToVersion(any(), any());
    }

    // --- revertToVersion tests ---


    @Test
    void revertToVersion_nullComment() throws IOException {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(Paths.get(uploadDirPath));
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(true);
            mockedFiles.when(() -> Files.readAllBytes(any(Path.class))).thenReturn(fileContent);
            mockedFiles.when(() -> Files.write(any(Path.class), any(byte[].class))).thenReturn(null);
            mockedFiles.when(() -> Files.probeContentType(any(Path.class))).thenReturn("application/pdf");
            mockedFiles.when(() -> Files.size(any(Path.class))).thenReturn((long) fileContent.length);

            DocumentVersion targetVersion = new DocumentVersion(
                mockDocument, 2, "/path/to/v2.pdf", 500L, mockUser, "Target version");
            targetVersion.setId(2L);
            targetVersion.setMimeType("application/pdf");
            targetVersion.setOriginalFilename("original_v2.pdf");

            when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 2))
                .thenReturn(Optional.of(targetVersion));
            when(versionRepository.findMaxVersionNumber(mockDocument)).thenReturn(Optional.of(5));
            when(versionRepository.findByDocumentAndIsCurrentVersionTrue(mockDocument))
                .thenReturn(Optional.empty()); // No current version for simplicity

            DocumentVersion revertedVersion = documentVersionService.revertToVersion(
                mockDocument.getId(), 2, mockUser, null); // Null comment

            assertNotNull(revertedVersion);
            assertEquals("Reverted to version 2", revertedVersion.getVersionComment());
            verify(versionRepository, times(1)).save(any(DocumentVersion.class));
            verify(diffRepository, never()).save(any(DocumentVersionDiff.class)); // No old version for diff
        }
    }


    @Test
    void revertToVersion_targetVersionNotFound() {
        when(documentService.getById(anyLong())).thenReturn(Optional.of(mockDocument)); // ensure doc exists
        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 2))
            .thenReturn(Optional.empty());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
            documentVersionService.revertToVersion(mockDocument.getId(), 2, mockUser, "Comment"));

        assertEquals("Version 2 not found for document 1", thrown.getMessage());
        verify(documentService, times(1)).getById(mockDocument.getId());
        verify(versionRepository, times(1)).findByDocumentAndVersionNumber(mockDocument, 2);
        verify(versionRepository, never()).save(any(DocumentVersion.class));
    }

    @Test
    void revertToVersion_fileForTargetVersionNotFound() throws IOException {
        DocumentVersion targetVersion = new DocumentVersion(
            mockDocument, 2, "/path/to/nonexistent.pdf", 500L, mockUser, "Target version");
        targetVersion.setId(2L);
        targetVersion.setMimeType("application/pdf");
        targetVersion.setOriginalFilename("nonexistent.pdf");


        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 2))
            .thenReturn(Optional.of(targetVersion));

        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(false); // File does not exist

            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
                documentVersionService.revertToVersion(mockDocument.getId(), 2, mockUser, "Comment"));

            assertEquals("File for version 2 no longer exists at path: /path/to/nonexistent.pdf", thrown.getMessage());
            verify(documentService, times(1)).getById(mockDocument.getId());
            verify(versionRepository, times(1)).findByDocumentAndVersionNumber(mockDocument, 2);
            mockedFiles.verify(() -> Files.exists(Paths.get("/path/to/nonexistent.pdf")), times(1));
            verify(versionRepository, never()).save(any(DocumentVersion.class));
        }
    }

    @Test
    void revertToVersion_ioExceptionDuringRead() throws IOException {
        DocumentVersion targetVersion = new DocumentVersion(
            mockDocument, 2, "/path/to/existing.pdf", 500L, mockUser, "Target version");
        targetVersion.setId(2L);
        targetVersion.setMimeType("application/pdf");
        targetVersion.setOriginalFilename("existing.pdf");


        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 2))
            .thenReturn(Optional.of(targetVersion));

        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(true);
            mockedFiles.when(() -> Files.readAllBytes(any(Path.class)))
                .thenThrow(new IOException("Error reading file"));

            IOException thrown = assertThrows(IOException.class, () ->
                documentVersionService.revertToVersion(mockDocument.getId(), 2, mockUser, "Comment"));

            assertTrue(thrown.getMessage().contains("Error reading file"));
            mockedFiles.verify(() -> Files.readAllBytes(Paths.get("/path/to/existing.pdf")), times(1));
            verify(versionRepository, never()).save(any(DocumentVersion.class));
        }
    }

    @Test
    void revertToVersion_ioExceptionDuringWrite() throws IOException {
        DocumentVersion targetVersion = new DocumentVersion(
            mockDocument, 2, "/path/to/existing.pdf", 500L, mockUser, "Target version");
        targetVersion.setId(2L);
        targetVersion.setOriginalFilename("existing_file.pdf");
        targetVersion.setMimeType("application/pdf");


        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 2))
            .thenReturn(Optional.of(targetVersion));
        when(versionRepository.findMaxVersionNumber(mockDocument)).thenReturn(Optional.of(5));


        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(Paths.get(uploadDirPath));
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(true);
            mockedFiles.when(() -> Files.readAllBytes(any(Path.class))).thenReturn(fileContent);
            mockedFiles.when(() -> Files.write(any(Path.class), any(byte[].class)))
                .thenThrow(new IOException("Error writing file")); // Simulate write error

            IOException thrown = assertThrows(IOException.class, () ->
                documentVersionService.revertToVersion(mockDocument.getId(), 2, mockUser, "Comment"));

            assertTrue(thrown.getMessage().contains("Error writing file"));
            mockedFiles.verify(() -> Files.write(any(Path.class), any(byte[].class)), times(1));
            verify(versionRepository, never()).save(any(DocumentVersion.class));
        }
    }

    @Test
    void revertToVersion_checksumAlgorithmNotFoundOnRevert() throws IOException {
        DocumentVersion targetVersion = new DocumentVersion(
            mockDocument, 2, "/path/to/existing.pdf", 500L, mockUser, "Target version");
        targetVersion.setId(2L);
        targetVersion.setOriginalFilename("existing_file.pdf");
        targetVersion.setMimeType("application/pdf");

        when(versionRepository.findByDocumentAndVersionNumber(mockDocument, 2))
            .thenReturn(Optional.of(targetVersion));
        when(versionRepository.findMaxVersionNumber(mockDocument)).thenReturn(Optional.of(5));

        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(Paths.get(uploadDirPath));
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(true);
            mockedFiles.when(() -> Files.readAllBytes(any(Path.class))).thenReturn(fileContent);
            mockedFiles.when(() -> Files.write(any(Path.class), any(byte[].class))).thenReturn(null);

            try (MockedStatic<MessageDigest> mockedDigest = mockStatic(MessageDigest.class)) {
                mockedDigest.when(() -> MessageDigest.getInstance(anyString()))
                    .thenThrow(new NoSuchAlgorithmException("SHA-256 not available for test"));

                RuntimeException thrown = assertThrows(RuntimeException.class, () ->
                    documentVersionService.revertToVersion(mockDocument.getId(), 2, mockUser, "Comment"));

                assertTrue(thrown.getMessage().contains("SHA-256 algorithm not available"));
                assertTrue(thrown.getCause() instanceof NoSuchAlgorithmException);
                verify(versionRepository, never()).save(any(DocumentVersion.class)); // No save due to checksum error
            }
        }
    }

    // Private helper method `createVersionDiff` coverage via `createNewVersion`
    @Test
    void createVersionDiff_mimeTypesDiffer() throws IOException {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.createDirectories(any(Path.class))).thenReturn(Paths.get(uploadDirPath));
            mockedFiles.when(() -> Files.isDirectory(any(Path.class))).thenReturn(true);
            mockedFiles.when(() -> Files.exists(any(Path.class))).thenReturn(false);
            mockedFiles.when(() -> Files.probeContentType(any(Path.class))).thenReturn("application/pdf"); // New MIME
            mockedFiles.when(() -> Files.size(any(Path.class)))
                .thenReturn((long) fileContent.length); // New size for diff calc

            doNothing().when(mockFile).transferTo(any(Path.class));

            DocumentVersion oldVersion = new DocumentVersion(
                mockDocument, 1, "/path/to/old.doc", 500L, mockUser, "Old version");
            oldVersion.setId(1L);
            oldVersion.setIsCurrentVersion(true);
            oldVersion.setMimeType("application/msword"); // Different MIME type
            oldVersion.setChecksum("oldchecksum");


            when(mockFile.getContentType()).thenReturn("application/pdf"); // New MIME type for new version

            when(versionRepository.findByDocumentAndIsCurrentVersionTrue(any(DocumentMetadata.class)))
                .thenReturn(Optional.of(oldVersion));
            when(versionRepository.findMaxVersionNumber(any(DocumentMetadata.class))).thenReturn(Optional.of(1));
            when(versionRepository.findByChecksum(anyString())).thenReturn(Optional.empty());


            DocumentVersion newVersion = documentVersionService.createNewVersion(
                mockDocument.getId(), mockFile, mockUser, "Minor update");

            verify(diffRepository, times(1)).save(argThat(diff ->
                diff.getDiffType() == DiffType.MAJOR_REVISION &&
                    diff.getFromVersion().getId().equals(oldVersion.getId()) &&
                    // Compare by ID since objects are often different mock instances
                    diff.getToVersion().getId().equals(newVersion.getId())
            ));
        }
    }

    @Test
    public void testCreateVersionDiff_FilesExist_MinorRevision() throws IOException {
        // Setup
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setVersionNumber(1);
        fromVersion.setFilePath("test1.txt");
        fromVersion.setFileSize(100L);

        DocumentVersion toVersion = new DocumentVersion();
        toVersion.setVersionNumber(2);
        toVersion.setFilePath("test2.txt");
        toVersion.setFileSize(105L);

        // Create temporary files
        Path fromPath = Files.createTempFile("test1", ".txt");
        Path toPath = Files.createTempFile("test2", ".txt");

        try {
            Files.writeString(fromPath, "line1\nline2\nline3\nline4\nline5\nline6\nline7\nline8\nline9\nline10");
            Files.writeString(toPath, "line1\nline2\nline3\nline4\nline5\nline6\nline7\nline8\nline9\nline10\nline11");

            fromVersion.setFilePath(fromPath.toString());
            toVersion.setFilePath(toPath.toString());

            // Execute
            DocumentVersionDiff result = documentVersionService.createVersionDiff(fromVersion, toVersion);

            // Verify
            assertEquals(fromVersion, result.getFromVersion());
            assertEquals(toVersion, result.getToVersion());
            assertEquals(1, result.getLinesAdded());
            assertEquals(0, result.getLinesRemoved());
            assertEquals(0, result.getLinesModified());
            assertEquals(DiffType.MINOR_REVISION, result.getDiffType());
            assertTrue(result.getChangesSummary().contains("Version 1 → 2: +1 lines, -0 lines, ~0 modified lines"));
        } finally {
            Files.deleteIfExists(fromPath);
            Files.deleteIfExists(toPath);
        }
    }

    @Test
    public void testCreateVersionDiff_FilesExist_ContentChange() throws IOException {
        // Setup
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setVersionNumber(1);
        fromVersion.setFilePath("test1.txt");
        fromVersion.setFileSize(100L);

        DocumentVersion toVersion = new DocumentVersion();
        toVersion.setVersionNumber(2);
        toVersion.setFilePath("test2.txt");
        toVersion.setFileSize(120L);

        // Create temporary files
        Path fromPath = Files.createTempFile("test1", ".txt");
        Path toPath = Files.createTempFile("test2", ".txt");

        try {
            Files.writeString(fromPath, "line1\nline2\nline3\nline4\nline5\nline6\nline7\nline8\nline9\nline10");
            Files.writeString(toPath,
                "line1\nline2\nmodified3\nline4\nline5\nline6\nline7\nline8\nline9\nline10\nnew11\nnew12");

            fromVersion.setFilePath(fromPath.toString());
            toVersion.setFilePath(toPath.toString());

            // Execute
            DocumentVersionDiff result = documentVersionService.createVersionDiff(fromVersion, toVersion);

            // Verify
            assertEquals(DiffType.CONTENT_CHANGE, result.getDiffType());
            assertEquals(2, result.getLinesAdded());
            assertEquals(0, result.getLinesRemoved());
            assertEquals(1, result.getLinesModified());
            assertTrue(result.getChangesSummary().contains("Version 1 → 2: +2 lines, -0 lines, ~1 modified lines"));
        } finally {
            Files.deleteIfExists(fromPath);
            Files.deleteIfExists(toPath);
        }
    }

    @Test
    public void testCreateVersionDiff_FilesExist_MajorRevision() throws IOException {
        // Setup
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setVersionNumber(1);
        fromVersion.setFilePath("test1.txt");
        fromVersion.setFileSize(100L);

        DocumentVersion toVersion = new DocumentVersion();
        toVersion.setVersionNumber(2);
        toVersion.setFilePath("test2.txt");
        toVersion.setFileSize(200L);

        // Create temporary files
        Path fromPath = Files.createTempFile("test1", ".txt");
        Path toPath = Files.createTempFile("test2", ".txt");

        try {
            Files.writeString(fromPath, "line1\nline2");
            Files.writeString(toPath, "completely\ndifferent\ncontent\nwith\nmany\nlines");

            fromVersion.setFilePath(fromPath.toString());
            toVersion.setFilePath(toPath.toString());

            // Execute
            DocumentVersionDiff result = documentVersionService.createVersionDiff(fromVersion, toVersion);

            // Verify
            assertEquals(DiffType.MAJOR_REVISION, result.getDiffType());
            assertTrue(result.getChangesSummary().contains("Version 1 → 2"));
        } finally {
            Files.deleteIfExists(fromPath);
            Files.deleteIfExists(toPath);
        }
    }

    @Test
    public void testCreateVersionDiff_EmptyOriginalFile() throws IOException {
        // Setup
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setVersionNumber(1);
        fromVersion.setFilePath("test1.txt");
        fromVersion.setFileSize(0L);

        DocumentVersion toVersion = new DocumentVersion();
        toVersion.setVersionNumber(2);
        toVersion.setFilePath("test2.txt");
        toVersion.setFileSize(50L);

        // Create temporary files
        Path fromPath = Files.createTempFile("test1", ".txt");
        Path toPath = Files.createTempFile("test2", ".txt");

        try {
            Files.writeString(fromPath, "");
            Files.writeString(toPath, "new content");

            fromVersion.setFilePath(fromPath.toString());
            toVersion.setFilePath(toPath.toString());

            // Execute
            DocumentVersionDiff result = documentVersionService.createVersionDiff(fromVersion, toVersion);

            // Verify - should be MAJOR_REVISION when originalLineCount is 0
            assertEquals(DiffType.MAJOR_REVISION, result.getDiffType());
        } finally {
            Files.deleteIfExists(fromPath);
            Files.deleteIfExists(toPath);
        }
    }

    @Test
    public void testCreateVersionDiff_FromFileDoesNotExist() throws IOException {
        // Setup
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setVersionNumber(1);
        fromVersion.setFilePath("nonexistent1.txt");
        fromVersion.setFileSize(100L);

        DocumentVersion toVersion = new DocumentVersion();
        toVersion.setVersionNumber(2);
        toVersion.setFilePath("nonexistent2.txt");
        toVersion.setFileSize(120L);

        // Execute
        DocumentVersionDiff result = documentVersionService.createVersionDiff(fromVersion, toVersion);

        // Verify
        assertEquals(fromVersion, result.getFromVersion());
        assertEquals(toVersion, result.getToVersion());
        assertEquals(DiffType.MAJOR_REVISION, result.getDiffType());
        assertEquals("File comparison unavailable - files not found", result.getChangesSummary());
        assertEquals(0, result.getLinesAdded());
        assertEquals(0, result.getLinesRemoved());
        assertEquals(0, result.getLinesModified());
    }

    @Test
    public void testCreateVersionDiff_ToFileDoesNotExist() throws IOException {
        // Setup
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setVersionNumber(1);
        fromVersion.setFileSize(100L);

        DocumentVersion toVersion = new DocumentVersion();
        toVersion.setVersionNumber(2);
        toVersion.setFilePath("nonexistent2.txt");
        toVersion.setFileSize(120L);

        // Create temporary file for from version only
        Path fromPath = Files.createTempFile("test1", ".txt");

        try {
            Files.writeString(fromPath, "content");
            fromVersion.setFilePath(fromPath.toString());

            // Execute
            DocumentVersionDiff result = documentVersionService.createVersionDiff(fromVersion, toVersion);

            // Verify
            assertEquals(DiffType.MAJOR_REVISION, result.getDiffType());
            assertEquals("File comparison unavailable - files not found", result.getChangesSummary());
            assertEquals(0, result.getLinesAdded());
            assertEquals(0, result.getLinesRemoved());
            assertEquals(0, result.getLinesModified());
        } finally {
            Files.deleteIfExists(fromPath);
        }
    }

    @Test
    public void testCreateVersionDiff_ExceptionDuringContentAnalysis() throws IOException {
        // Setup
        DocumentVersion fromVersion = new DocumentVersion();
        fromVersion.setVersionNumber(1);
        fromVersion.setFilePath("test1.txt");
        fromVersion.setFileSize(100L);

        DocumentVersion toVersion = new DocumentVersion();
        toVersion.setVersionNumber(2);
        toVersion.setFilePath("test2.txt");
        toVersion.setFileSize(120L);

        // Create temporary files
        Path fromPath = Files.createTempFile("test1", ".txt");
        Path toPath = Files.createTempFile("test2", ".txt");

        try {
            Files.writeString(fromPath, "content");
            Files.writeString(toPath, "different content");

            fromVersion.setFilePath(fromPath.toString());
            toVersion.setFilePath(toPath.toString());

            // Delete files after setting paths to cause exception during content reading
            Files.delete(fromPath);
            Files.delete(toPath);

            // Execute
            DocumentVersionDiff result = documentVersionService.createVersionDiff(fromVersion, toVersion);

            // Verify fallback behavior
            assertEquals(DiffType.MAJOR_REVISION, result.getDiffType());
            assertFalse(result.getChangesSummary().contains("Content analysis failed"));
            assertFalse(result.getChangesSummary().contains("Version 1 → 2: Size change +20 bytes"));
            assertEquals(0, result.getLinesAdded());
            assertEquals(0, result.getLinesRemoved());
            assertEquals(0, result.getLinesModified());
        } finally {
            Files.deleteIfExists(fromPath);
            Files.deleteIfExists(toPath);
        }
    }

    @Test
    public void testCompareLines_IdenticalContent() throws IOException {
        // Setup
        String fromContent = "line1\nline2\nline3";
        String toContent = "line1\nline2\nline3";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(3, result.originalLineCount);
        assertEquals(0, result.linesAdded);
        assertEquals(0, result.linesRemoved);
        assertEquals(0, result.linesModified);
    }

    @Test
    public void testCompareLines_LinesAdded() throws IOException {
        // Setup
        String fromContent = "line1\nline2";
        String toContent = "line1\nline2\nline3\nline4";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(2, result.originalLineCount);
        assertEquals(2, result.linesAdded);
        assertEquals(0, result.linesRemoved);
        assertEquals(0, result.linesModified);
    }

    @Test
    public void testCompareLines_LinesRemoved() throws IOException {
        // Setup
        String fromContent = "line1\nline2\nline3\nline4";
        String toContent = "line1\nline2";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(4, result.originalLineCount);
        assertEquals(0, result.linesAdded);
        assertEquals(2, result.linesRemoved);
        assertEquals(0, result.linesModified);
    }

    @Test
    public void testCompareLines_LinesModified() throws IOException {
        // Setup
        String fromContent = "line1\nline2\nline3";
        String toContent = "line1\nmodified2\nline3";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(3, result.originalLineCount);
        assertEquals(0, result.linesAdded);
        assertEquals(0, result.linesRemoved);
        assertEquals(1, result.linesModified);
    }

    @Test
    public void testCompareLines_LineFoundLaterInTo() throws IOException {
        // Setup - line from 'from' appears later in 'to'
        String fromContent = "line1\nline2\nline3";
        String toContent = "line1\nnewline\nline2\nline3";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(3, result.originalLineCount);
        assertEquals(1, result.linesAdded);
        assertEquals(0, result.linesRemoved);
        assertEquals(0, result.linesModified);
    }

    @Test
    public void testCompareLines_LineFoundLaterInFrom() throws IOException {
        // Setup - line from 'to' appears later in 'from'
        String fromContent = "line1\nline2\nline3\nline4";
        String toContent = "line1\nline3\nline4";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(4, result.originalLineCount);
        assertEquals(0, result.linesAdded);
        assertEquals(1, result.linesRemoved);
        assertEquals(0, result.linesModified);
    }

    @Test
    public void testCompareLines_ComplexChanges() throws IOException {
        // Setup - mix of additions, removals, and modifications
        String fromContent = "line1\nline2\nline3\nline4\nline5";
        String toContent = "line1\nmodified2\nline3\nnewline\nline5\nextraline";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(5, result.originalLineCount);
        assertTrue(result.linesAdded > 0 || result.linesRemoved > 0 || result.linesModified > 0);
    }

    @Test
    public void testCompareLines_EmptyFromContent() throws IOException {
        // Setup
        String fromContent = "";
        String toContent = "line1\nline2";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(0, result.originalLineCount);
        assertEquals(2, result.linesAdded);
        assertEquals(0, result.linesRemoved);
        assertEquals(0, result.linesModified);
    }

    @Test
    public void testCompareLines_EmptyToContent() throws IOException {
        // Setup
        String fromContent = "line1\nline2";
        String toContent = "";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(2, result.originalLineCount);
        assertEquals(0, result.linesAdded);
        assertEquals(2, result.linesRemoved);
        assertEquals(0, result.linesModified);
    }

    @Test
    public void testCompareLines_BothEmpty() throws IOException {
        // Setup
        String fromContent = "";
        String toContent = "";

        // Execute
        DocumentVersionService.LineComparisonResult result = documentVersionService.compareLines(fromContent, toContent);

        // Verify
        assertEquals(0, result.originalLineCount);
        assertEquals(0, result.linesAdded);
        assertEquals(0, result.linesRemoved);
        assertEquals(0, result.linesModified);
    }

    @Test
    public void testReadLines_NormalContent() throws IOException {
        // Setup
        String content = "line1\nline2\nline3";

        // Execute
        List<String> result = documentVersionService.readLines(content);

        // Verify
        assertEquals(3, result.size());
        assertEquals("line1", result.get(0));
        assertEquals("line2", result.get(1));
        assertEquals("line3", result.get(2));
    }

    @Test
    public void testReadLines_EmptyContent() throws IOException {
        // Setup
        String content = "";

        // Execute
        List<String> result = documentVersionService.readLines(content);

        // Verify
        assertEquals(0, result.size());
    }

    @Test
    public void testReadLines_SingleLine() throws IOException {
        // Setup
        String content = "singleline";

        // Execute
        List<String> result = documentVersionService.readLines(content);

        // Verify
        assertEquals(1, result.size());
        assertEquals("singleline", result.get(0));
    }

    @Test
    public void testReadLines_TrailingNewline() throws IOException {
        // Setup
        String content = "line1\nline2\n";

        // Execute
        List<String> result = documentVersionService.readLines(content);

        // Verify
        assertEquals(2, result.size());
        assertEquals("line1", result.get(0));
        assertEquals("line2", result.get(1));
    }

    @Test
    public void testLineComparisonResult_Constructor() {
        // Execute
        DocumentVersionService.LineComparisonResult result = new DocumentVersionService.LineComparisonResult(10, 5, 3, 2);

        // Verify
        assertEquals(10, result.originalLineCount);
        assertEquals(5, result.linesAdded);
        assertEquals(3, result.linesRemoved);
        assertEquals(2, result.linesModified);
    }

}