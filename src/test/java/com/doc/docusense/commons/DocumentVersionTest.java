package com.doc.docusense.commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class DocumentVersionTest {

    private DocumentVersion documentVersion;

    @Mock
    private DocumentMetadata mockDocumentMetadata;

    @Mock
    private User mockUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Initialize with default constructor for some tests
        documentVersion = new DocumentVersion();
    }

    @Test
    void testNoArgsConstructor() {
        assertNotNull(documentVersion);
        assertNull(documentVersion.getId());
        assertNull(documentVersion.getDocument());
        assertNull(documentVersion.getVersionNumber());
        assertNull(documentVersion.getFilePath());
        assertNull(documentVersion.getFileSize());
        assertNull(documentVersion.getChecksum());
        assertNull(documentVersion.getCreatedBy());
        assertNull(documentVersion.getCreatedAt());
        assertNull(documentVersion.getVersionComment());
        assertFalse(documentVersion.getIsCurrentVersion());
        assertNull(documentVersion.getMimeType());
        assertNull(documentVersion.getOriginalFilename());
    }

    @Test
    void testAllArgsConstructor() {
        String filePath = "/path/to/file.pdf";
        Long fileSize = 1024L;
        String versionComment = "Initial version";
        Integer versionNumber = 1;

        DocumentVersion newDocumentVersion = new DocumentVersion(
            mockDocumentMetadata, versionNumber, filePath,
            fileSize, mockUser, versionComment
        );

        assertNotNull(newDocumentVersion);
        assertEquals(mockDocumentMetadata, newDocumentVersion.getDocument());
        assertEquals(versionNumber, newDocumentVersion.getVersionNumber());
        assertEquals(filePath, newDocumentVersion.getFilePath());
        assertEquals(fileSize, newDocumentVersion.getFileSize());
        assertEquals(mockUser, newDocumentVersion.getCreatedBy());
        assertEquals(versionComment, newDocumentVersion.getVersionComment());
        assertTrue(newDocumentVersion.getIsCurrentVersion()); // Should be true by constructor
        // createdAt, id, checksum, mimeType, originalFilename are not set by this constructor
        assertNull(newDocumentVersion.getId());
        assertNull(newDocumentVersion.getCreatedAt());
        assertNull(newDocumentVersion.getChecksum());
        assertNull(newDocumentVersion.getMimeType());
        assertNull(newDocumentVersion.getOriginalFilename());
    }


    @Test
    void testIdGetterAndSetter() {
        Long id = 1L;
        documentVersion.setId(id);
        assertEquals(id, documentVersion.getId());
    }

    @Test
    void testDocumentGetterAndSetter() {
        documentVersion.setDocument(mockDocumentMetadata);
        assertEquals(mockDocumentMetadata, documentVersion.getDocument());
    }

    @Test
    void testVersionNumberGetterAndSetter() {
        Integer versionNumber = 5;
        documentVersion.setVersionNumber(versionNumber);
        assertEquals(versionNumber, documentVersion.getVersionNumber());
    }

    @Test
    void testFilePathGetterAndSetter() {
        String filePath = "/another/path/document.docx";
        documentVersion.setFilePath(filePath);
        assertEquals(filePath, documentVersion.getFilePath());
    }

    @Test
    void testFileSizeGetterAndSetter() {
        Long fileSize = 2048L;
        documentVersion.setFileSize(fileSize);
        assertEquals(fileSize, documentVersion.getFileSize());
    }

    @Test
    void testChecksumGetterAndSetter() {
        String checksum = "abcdef1234567890";
        documentVersion.setChecksum(checksum);
        assertEquals(checksum, documentVersion.getChecksum());
    }

    @Test
    void testCreatedByGetterAndSetter() {
        documentVersion.setCreatedBy(mockUser);
        assertEquals(mockUser, documentVersion.getCreatedBy());
    }

    @Test
    void testCreatedAtGetterAndSetter() {
        LocalDateTime now = LocalDateTime.now();
        documentVersion.setCreatedAt(now);
        assertEquals(now, documentVersion.getCreatedAt());
    }

    @Test
    void testVersionCommentGetterAndSetter() {
        String comment = "Minor revision for review.";
        documentVersion.setVersionComment(comment);
        assertEquals(comment, documentVersion.getVersionComment());
    }

    @Test
    void testIsCurrentVersionGetterAndSetter() {
        documentVersion.setIsCurrentVersion(true);
        assertTrue(documentVersion.getIsCurrentVersion());
        documentVersion.setIsCurrentVersion(false);
        assertFalse(documentVersion.getIsCurrentVersion());
    }

    @Test
    void testMimeTypeGetterAndSetter() {
        String mimeType = "application/pdf";
        documentVersion.setMimeType(mimeType);
        assertEquals(mimeType, documentVersion.getMimeType());
    }

    @Test
    void testOriginalFilenameGetterAndSetter() {
        String originalFilename = "my_report_final.pdf";
        documentVersion.setOriginalFilename(originalFilename);
        assertEquals(originalFilename, documentVersion.getOriginalFilename());
    }

    @Test
    void testLombokGeneratedMethods() {
        // Test toString(), equals(), and hashCode() generated by @Data
        DocumentVersion dv1 = new DocumentVersion();
        dv1.setId(1L);
        dv1.setVersionNumber(1);
        dv1.setFilePath("/path/a");

        DocumentVersion dv2 = new DocumentVersion();
        dv2.setId(1L);
        dv2.setVersionNumber(1);
        dv2.setFilePath("/path/a");

        DocumentVersion dv3 = new DocumentVersion();
        dv3.setId(2L);
        dv3.setVersionNumber(2);
        dv3.setFilePath("/path/b");

        // Test equals()
        assertEquals(dv1, dv2);
        assertNotEquals(dv1, dv3);

        // Test hashCode()
        assertEquals(dv1.hashCode(), dv2.hashCode());
        assertNotEquals(dv1.hashCode(), dv3.hashCode());

        // Test toString() - just ensure it doesn't throw an error and contains some fields
        String toStringResult = dv1.toString();
        assertTrue(toStringResult.contains("id=1"));
        assertTrue(toStringResult.contains("versionNumber=1"));
        assertTrue(toStringResult.contains("filePath=/path/a"));
    }
}