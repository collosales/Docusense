package com.doc.docusense.commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class DocumentMetadataTest {

    @Test
    void constructor(){
        DocumentMetadata documentMetadata = new DocumentMetadata();
        assertNull(documentMetadata.getCreatedAt());
        assertNull(documentMetadata.getFilename());
    }

    @Test
    void detectExtension() {
        assertEquals("", DocumentMetadata.detectExtension(null));
        assertEquals("", DocumentMetadata.detectExtension(" "));
        assertEquals("", DocumentMetadata.detectExtension("."));
        assertEquals("", DocumentMetadata.detectExtension("DocuIntelligencepdf"));
        assertEquals("pdf", DocumentMetadata.detectExtension("DocuIntelligence.pdf"));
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
        assertEquals("application/pdf", documentMetadata.getMimeType());
        documentMetadata.setMimeType("docu/pdf");
        assertEquals("docu/pdf", documentMetadata.getMimeType());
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
        assertEquals(102400, documentMetadata.getSize());
        documentMetadata.setSize(204800);
        assertEquals(204800, documentMetadata.getSize());
    }

    @Test
    void testToString() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
            "application/pdf",
            "pdf",
            102400,
            "/uploads/documents/DocuIntelligence.pdf");
        assertEquals(
            "The Metadata of the file is given by the id: 0', filename: 'DocuIntelligence.pdf', mimeType: 'application/pdf', extension: 'pdf', size: 102400 and path: '/uploads/documents/DocuIntelligence.pdf'",
            documentMetadata.toString());
    }
}