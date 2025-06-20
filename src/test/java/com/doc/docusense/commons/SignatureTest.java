package com.doc.docusense.commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SignatureTest {

    @Test
    void isSigned() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        User person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        Signature signature = new Signature(documentMetadata, person, Dept.FINANCIAL);
        assertFalse(signature.isSigned());
        Signature signature2 = new Signature(documentMetadata, Dept.FINANCIAL);
        assertFalse(signature2.isSigned());
        Signature signature3 = new Signature(documentMetadata, person);
        assertFalse(signature3.isSigned());
    }


    @Test
    void updateSigned() {
        DocumentMetadata documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        User person = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        Signature signature = new Signature(documentMetadata, person, Dept.FINANCIAL);
        assertFalse(signature.isSigned());
        signature.updateSigned();
        assertTrue(signature.isSigned());
    }
}