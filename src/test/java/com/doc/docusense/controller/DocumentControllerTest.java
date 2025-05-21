package com.doc.docusense.controller;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataResponse;
import com.doc.docusense.facade.DocumentFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentController.class)
@Import(DocumentControllerTest.MockConfig.class)
public class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

//    @MockBean //will need a different option at some point since this is marked as deprecated
//    private FileFacade facade;

    @Autowired
    private DocumentFacade facade;

    @TestConfiguration
    static class MockConfig {
        @Bean
        public DocumentFacade documentFacade() {
            return mock(DocumentFacade.class);
        }
    }

   /* @WithMockUser
    @Test
    void testDetectEndpointReturnsMetadata() throws Exception {
        DocumentMetadataResponse response = new DocumentMetadataResponse();
        DocumentMetadata documentMetadata = new DocumentMetadata();
        documentMetadata.setFilename("test.txt");
        documentMetadata.setMimeType("text/plain");
        response.setDocumentMetadata(documentMetadata);
        response.setStatus("success");

       when(facade.detectFile("uploads/test.txt")).thenReturn(response);

       mockMvc.perform(get("/api/documents/detect")
                       .param("filename", "test.txt"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.documentMetadata.filename").value("test.txt"))
               .andExpect(jsonPath("$.mimeType").value("text/plain"));
    }*/
}
