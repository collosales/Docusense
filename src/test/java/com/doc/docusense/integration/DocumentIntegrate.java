package com.doc.docusense.integration;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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

    @MockBean(name = "userService")
    private UserService userService;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void uploadAndDetectAndGetAndDelete() throws Exception {
        try (MockedStatic<JwtTokenUtil> jwtMock = mockStatic(JwtTokenUtil.class)) {
            jwtMock.when(() -> JwtTokenUtil.extractToken(any(HttpServletRequest.class)))
                    .thenReturn("mock.valid.jwt");

            jwtMock.when(() -> JwtTokenUtil.extractEmail("mock.valid.jwt"))
                    .thenReturn("harshm1624@gmail.com");


            User user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");

            when(userService.findByEmail(any()))
                    .thenReturn(Optional.of(user));

            byte[] dummyPdf = "%PDF‑1.4\n100 object maps are made\n<< /Catalog >>\nDocuSenseApplication!\n".getBytes();
            MockMultipartFile file = new MockMultipartFile(
                    "document",
                    "test.pdf",
                    MediaType.APPLICATION_PDF_VALUE,
                    dummyPdf
            );

            // upload file
            MvcResult uploadResult = mockMvc.perform(multipart("/api/documents/upload")
                            .file(file)
                            .header("Authorization", "Bearer " + "mock.valid.jwt"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(org.hamcrest.Matchers.containsString("success")))
                    .andReturn();

            String responseContent = uploadResult.getResponse().getContentAsString();

            String savedPath = responseContent.replace("Uploaded successfully: ", "").trim();

            // detect metadata for uploaded file
            mockMvc.perform(get("/api/documents/extensions/" + "pdf"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
            repository.flush();
            List<DocumentMetadata> docs = repository.findAll();
//            DocumentMetadata meta = docs.get(0);
//            assertThat(meta.getFilename()).isEqualTo("test.pdf");
//
//            // delete by id
//            mockMvc.perform(delete("/api/documents/{id}", meta.getId()))
//                    .andExpect(status().isOk());
//            assertThat(repository.existsById(meta.getId())).isFalse();
        }
    }
}
