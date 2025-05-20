package com.doc.docusense.dto;

import com.doc.docusense.dto.DocumentMetadataResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DocumentMetadataResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testJsonSerialization() throws Exception {
        DocumentMetadataResponse response = new DocumentMetadataResponse();
        response.setDocumentname("test.pdf");
        response.setMimeType("application/pdf");
        response.setSize(12345L);
        response.setExtension("pdf");
        response.setStatus("success");

        String json = objectMapper.writeValueAsString(response);
        assertTrue(json.contains("\"documentname\":\"test.pdf\""));
        assertTrue(json.contains("\"mimeType\":\"application/pdf\""));
    }

    @Test
    void testJsonDeserialization() throws Exception {
        String json = """
                {
                    "documentname": "sample.txt",
                    "mimeType": "text/plain",
                    "size": 2048,
                    "extension": "txt",
                    "status": "success"
                }
                """;

        DocumentMetadataResponse response = objectMapper.readValue(json, DocumentMetadataResponse.class);

        assertEquals("sample.txt", response.getDocumentname());
        assertEquals("text/plain", response.getMimeType());
        assertEquals(2048, response.getSize());
        assertEquals("txt", response.getExtension());
        assertEquals("success", response.getStatus());
    }
}
