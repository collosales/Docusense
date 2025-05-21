package com.doc.docusense.dto;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static com.doc.docusense.commons.Status.IN_REVIEW;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DocumentMetadataResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testJsonSerialization() throws Exception {
        DocumentMetadataResponse response = new DocumentMetadataResponse();
        DocumentMetadata metadata = new DocumentMetadata();
        metadata.setFilename("test.pdf");
        metadata.setMimeType("application/pdf");
        metadata.setSize(12345L);
        metadata.setExtension("pdf");
        response.setDocumentMetadata(metadata);
        response.setStatus("success");

        String json = objectMapper.writeValueAsString(response);
        assertTrue(json.contains("\"documentMetadata\":" + objectMapper.writeValueAsString(metadata)));
        assertTrue(json.contains("\"status\":\"success\""));
    }

    @Test
    void testJsonDeserialization() throws Exception {
        String json = """
                {
                    "filename": "sample.txt",
                    "mimeType": "text/plain",
                    "size": 2048,
                    "extension": "txt",
                    "status": "IN_REVIEW"
                }
                """;

        DocumentMetadata response = objectMapper.readValue(json, DocumentMetadata.class);
        DocumentMetadataResponse deserializedResponse = new DocumentMetadataResponse();
        deserializedResponse.setDocumentMetadata(response);
        deserializedResponse.setStatus("success");

        assertEquals("sample.txt", deserializedResponse.getDocumentMetadata().getFilename());
        assertEquals("text/plain", deserializedResponse.getDocumentMetadata().getMimeType());
        assertEquals(2048, deserializedResponse.getDocumentMetadata().getSize());
        assertEquals("txt", deserializedResponse.getDocumentMetadata().getExtension());
        assertEquals(IN_REVIEW, deserializedResponse.getDocumentMetadata().getStatus());
        assertEquals("success", deserializedResponse.getStatus());
    }
}
