package com.doc.docusense;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DocumentMetadataTest {

    @Test
    void getId() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf", "application/pdf", "pdf", 102400, "/uploads/documents/DocuIntelligence.pdf", "UPLOADED");
        assertEquals(0,documentMetadata.getId());
    }

    @Test
    void setId() {
    }

    @Test
    void getCreatedAt() {
    }

    @Test
    void getUpdatedAt() {
    }

    @Test
    void getFilename() {
    }

    @Test
    void getMimeType() {
    }

    @Test
    void getExtension() {
    }

    @Test
    void getSize() {
    }

    @Test
    void getPath() {
    }

    @Test
    void getStatus() {
    }

    @Test
    void setFilename() {
    }

    @Test
    void setMimeType() {
    }

    @Test
    void setExtension() {
    }

    @Test
    void setSize() {
    }

    @Test
    void setPath() {
    }

    @Test
    void setStatus() {
    }

    @Test
    void testEquals() {
    }

    @Test
    void testHashCode() {
    }

    @Test
    void testToString() {
    }
}