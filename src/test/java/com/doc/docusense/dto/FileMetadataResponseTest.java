package com.doc.docusense.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileMetadataResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testJsonSerialization() throws Exception {
        FileMetadataResponse response = new FileMetadataResponse();
        response.setFilename("test.pdf");
        response.setMimeType("application/pdf");
        response.setSize(12345L);
        response.setExtension("pdf");
        response.setStatus("success");

        String json = objectMapper.writeValueAsString(response);
        assertTrue(json.contains("\"filename\":\"test.pdf\""));
        assertTrue(json.contains("\"mimeType\":\"application/pdf\""));
    }

    @Test
    void testJsonDeserialization() throws Exception {
        String json = """
                {
                    "filename": "sample.txt",
                    "mimeType": "text/plain",
                    "size": 2048,
                    "extension": "txt",
                    "status": "success"
                }
                """;

        FileMetadataResponse response = objectMapper.readValue(json, FileMetadataResponse.class);

        assertEquals("sample.txt", response.getFilename());
        assertEquals("text/plain", response.getMimeType());
        assertEquals(2048, response.getSize());
        assertEquals("txt", response.getExtension());
        assertEquals("success", response.getStatus());
    }
}
