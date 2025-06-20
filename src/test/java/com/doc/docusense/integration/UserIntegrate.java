package com.doc.docusense.integration;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.dto.UserRegistrationDTO;
import com.doc.docusense.repos.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Assertions;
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
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
public class UserIntegrate {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository repository;

    @Autowired
    private ObjectMapper objectMapper;

    private final String testEmail = "harshm1624@gmail.com";

    @BeforeEach
    void setUp() {
        //repository.deleteAll();
    }

    @Test
    void registerAndLoginAndCheckAuthStatusAndLogoutApplication() throws Exception {

        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.setDept(Dept.FINANCIAL);
        dto.setEmail(testEmail);
        dto.setPassword("PasswordDocu@1234");
        dto.setConfirmPassword("PasswordDocu@1234");
        dto.setFirstName("Harry");
        dto.setSurname("Mishra");


        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.email").value(testEmail));


        MvcResult result = mockMvc.perform(post("/api/users/login")
                        .param("email", testEmail)
                        .param("password", "PasswordDocu@1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

        MockHttpServletResponse response = result.getResponse();
        Assertions.assertNotNull(response.getCookie("jwt_token"));

        String jsonResponse = response.getContentAsString();
        JsonNode root = objectMapper.readTree(jsonResponse);
        Long userId = root.path("user").path("id").asLong();
        assertThat(repository.existsById(userId)).isTrue();

        String jwt = result.getResponse().getCookie("jwt_token").getValue();

        mockMvc.perform(get("/api/users/auth-status")
                        .cookie(new Cookie("jwt_token", jwt)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.email").value(testEmail));

        mockMvc.perform(post("/api/users/logout")
                        .cookie(new Cookie("jwt_token", jwt)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Logged out")));
    }
}
