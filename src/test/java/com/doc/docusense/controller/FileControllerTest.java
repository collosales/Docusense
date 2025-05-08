package com.doc.docusense.controller;

import com.doc.docusense.dto.FileMetadataResponse;
import com.doc.docusense.facade.FileFacade;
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

@WebMvcTest(FileController.class)
@Import(FileControllerTest.MockConfig.class)
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

//    @MockBean //will need a different option at some point since this is marked as deprecated
//    private FileFacade facade;

    @Autowired
    private FileFacade facade;

    @TestConfiguration
    static class MockConfig {
        @Bean
        public FileFacade fileFacade() {
            return mock(FileFacade.class);
        }
    }

    @WithMockUser
    @Test
    void testDetectEndpointReturnsMetadata() throws Exception {
        FileMetadataResponse response = new FileMetadataResponse();
        response.setFilename("test.txt");
        response.setMimeType("text/plain");
        response.setStatus("success");

        when(facade.detectFile("uploads/test.txt")).thenReturn(response);

        mockMvc.perform(get("/api/files/detect")
                        .param("filename", "test.txt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filename").value("test.txt"))
                .andExpect(jsonPath("$.mimeType").value("text/plain"));
    }
}
