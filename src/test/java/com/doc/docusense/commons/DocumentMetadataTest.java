package com.doc.docusense.commons;

import com.doc.docusense.commons.DocumentMetadata;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DocumentMetadataTest {

    @Test
    void testToString() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        assertEquals("The Metadata of the file is given by the id: 0', filename: 'DocuIntelligence.pdf', mimeType: 'application/pdf', extension: 'pdf', size: 102400 and path: '/uploads/documents/DocuIntelligence.pdf'", documentMetadata.toString());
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
    }
}