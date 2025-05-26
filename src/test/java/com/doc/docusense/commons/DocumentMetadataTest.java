package com.doc.docusense.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class DocumentMetadataTest {

    @Test
    void testToString() {
    void getId() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(0, documentMetadata.getId());
    }

    @Test
    void setId() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(0, documentMetadata.getId());
        documentMetadata.setId(1);
        assertEquals(1, documentMetadata.getId());
    }

    @Test
    void getCreatedAt() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        DocumentMetadata documentMetadataClone = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(documentMetadata.getCreatedAt(), documentMetadataClone.getCreatedAt());
    }

    @Test
    void getUpdatedAt() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        DocumentMetadata documentMetadataClone = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(documentMetadata.getUpdatedAt(), documentMetadataClone.getUpdatedAt());
    }

    @Test
    void getFilename() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("DocuIntelligence.pdf", documentMetadata.getFilename());
    }

    @Test
    void getMimeType() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("application/pdf", documentMetadata.getMimeType());
    }

    @Test
    void getExtension() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("pdf", documentMetadata.getExtension());
    }

    @Test
    void getSize() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(102400, documentMetadata.getSize());
    }

    @Test
    void getPath() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("/uploads/documents/DocuIntelligence.pdf", documentMetadata.getPath());
    }

    @Test
    void setFilename() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("The Metadata of the file is given by the id: 0', filename: 'DocuIntelligence.pdf', mimeType: 'application/pdf', extension: 'pdf', size: 102400 and path: '/uploads/documents/DocuIntelligence.pdf'", documentMetadata.toString());
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("DocuIntelligence.pdf", documentMetadata.getFilename());
        documentMetadata.setFilename("Docu.pdf");
        assertEquals("Docu.pdf", documentMetadata.getFilename());
    }

    @Test
    void testEquals() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        DocumentMetadata documentMetadata2 = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(documentMetadata, documentMetadata2);
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("application/pdf", documentMetadata.getMimeType());
        documentMetadata.setMimeType("docu/pdf");
        assertEquals("docu/pdf", documentMetadata.getMimeType());
    }

    @Test
    void setExtension() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("pdf", documentMetadata.getExtension());
        documentMetadata.setExtension("docx");
        assertEquals("docx", documentMetadata.getExtension());
    }

    @Test
    void testHashCode() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        DocumentMetadata documentMetadata2 = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(documentMetadata.hashCode(), documentMetadata2.hashCode());
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(102400, documentMetadata.getSize());
        documentMetadata.setSize(204800);
        assertEquals(204800, documentMetadata.getSize());
    }

    @Test
    void setPath() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("/uploads/documents/DocuIntelligence.pdf", documentMetadata.getPath());
        documentMetadata.setPath("/downloads/documents/DocuIntelligence.pdf");
        assertEquals("/downloads/documents/DocuIntelligence.pdf", documentMetadata.getPath());
    }

    @Test
    void testToString() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(
            "The Metadata of the file is given by the id: 0', filename: 'DocuIntelligence.pdf', mimeType: 'application/pdf', extension: 'pdf', size: 102400and path: '/uploads/documents/DocuIntelligence.pdf'",
            documentMetadata.toString());
    }
}