package com.doc.docusense.controller;

import com.doc.docusense.facade.DocumentFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(DocumentController.class)
@Import(DocumentControllerTest.MockConfig.class)
public class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

//    @MockBean //will need a different option at some point since this is marked as deprecated
//    private FileFacade facade;

    @Autowired
    private DocumentFacade facade;

//    @Autowired
//    private Workflow workflow;
//
//    @Autowired
//    private UserService userService;

    @TestConfiguration
    static class MockConfig {
        @Bean
        public DocumentFacade documentFacade() {
            return mock(DocumentFacade.class);
        }
//        @Bean
//        public Workflow workflow() {return mock(Workflow.class);}
//        @Bean
//        public UserService userService() {return mock(UserService.class);
//        }

    }

    /*@WithMockUser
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
                       .param("documentname", "test.txt"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.documentMetadata.filename").value("test.txt"))
               .andExpect(jsonPath("$.documentMetadata.mimeType").value("text/plain"))
               .andDo(print());
    }*/
}
