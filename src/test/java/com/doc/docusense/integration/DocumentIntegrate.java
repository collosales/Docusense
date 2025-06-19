package com.doc.docusense.integration;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.repos.DocumentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        classes = com.doc.docusense.DocusenseApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        // you can inline the Hibernate DDL if you want:
        properties = {
                "spring.jpa.hibernate.ddl-auto=create-drop"
        }
)
@AutoConfigureMockMvc(addFilters = false)
@ImportAutoConfiguration(exclude = {
        SecurityAutoConfiguration.class,
        SecurityFilterAutoConfiguration.class
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class DocumentIntegrate {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DocumentRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

//    @Test
//    void uploadAndDetectAndGetAndDelete() throws Exception {
//
//        byte[] dummyPdf = "%PDF‑1.4\n100 object maps are made\n<< /Catalog >>\nDocuSenseApplication!\n".getBytes();
//        MockMultipartFile file = new MockMultipartFile(
//                "document",
//                "test.pdf",
//                MediaType.APPLICATION_PDF_VALUE,
//                dummyPdf
//        );
//
//        // upload file
//        MvcResult uploadResult = mockMvc.perform(multipart("/api/documents/upload")
//                        .file(file))
//                .andExpect(status().isOk())
//                .andExpect(content().string(org.hamcrest.Matchers.containsString("success")))
//                .andReturn();
//
//        String responseContent = uploadResult.getResponse().getContentAsString();
//
//        String savedPath = responseContent.replace("Uploaded successfully: ", "").trim();
//
//        // detect metadata for uploaded file
//        mockMvc.perform(get("/api/documents/detect")
//                        .param("filename", "test.pdf"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value("success"))
//                .andExpect(jsonPath("$.documentMetadata.filename").value("test.pdf"));
//        List<DocumentMetadata> docs = repository.findAll();
//        DocumentMetadata meta = docs.get(1);
//        assertThat(meta.getFilename()).isEqualTo("test.pdf");
//
//        // get metadata by path
////        mockMvc.perform(get("/api/documents/{path}", "uploads/test.pdf")) //change to uploads\\ for window runs locally
////                .andExpect(status().isOk())
////                .andExpect(jsonPath("$.filename").value("test.pdf"));
//
//        //second op
////        mockMvc.perform(get("/api/documents/{path}", savedPath))
////                .andExpect(status().isOk())
////                .andExpect(jsonPath("$.filename").value("test.pdf"));
//
//        // delete by id
//        mockMvc.perform(delete("/api/documents/{id}", meta.getId()))
//                .andExpect(status().isOk());
//        assertThat(repository.existsById(meta.getId())).isFalse();
//    }
}
