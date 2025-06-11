package com.doc.docusense.controller;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.util.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class HtmlControllerTest {

    private MockMvc mockMvc;
    @Mock
    private JwtTokenUtil jwtTokenUtil;
    @InjectMocks
    private HtmlController htmlController;

    private Optional<DocumentMetadata> optional;
    private DocumentMetadata docu;

    @BeforeEach
    void setUp() {
        // Set up MockMvc with the controller
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .setViewResolvers((viewName, locale) -> (model, request, response) -> {
                    response.getWriter().write("view: " + viewName);
                })
                .build();
    }

    @Test
    void redirectToLogin() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/logini"));
    }

    @Test
    void homeLoggedIn() throws Exception {
        when(jwtTokenUtil.validateToken(anyString())).thenReturn(true);
        mockMvc.perform(get("/upload").header("Authorization", "Bearer valid_token")) //
                .andExpect(status().isOk())
                .andExpect(view().name("upload"));
        verify(jwtTokenUtil).validateToken(anyString());

    }

    @Test
    void homeNotLoggedIn() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        mockMvc.perform(get("/upload"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/logini"));

        verify(jwtTokenUtil, never()).validateToken(anyString());
    }

    @Test
    void loginPageNotLoggedIn() throws Exception {
        when(jwtTokenUtil.validateToken(anyString())).thenReturn(false);
        mockMvc.perform(get("/logini").header("Authorization", "Bearer valid_token")) //
                    .andExpect(status().isOk())
                    .andExpect(view().name("login"));
        verify(jwtTokenUtil).validateToken(anyString());
    }

    @Test
    void loginPageLoggedIn() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        when(jwtTokenUtil.validateToken(anyString())).thenReturn(true);

        mockMvc.perform(get("/logini").header("Authorization", "Bearer valid_token")) //
                .andExpect(status().is3xxRedirection())
                .andExpect(view().name("redirect:/upload"));

        verify(jwtTokenUtil).validateToken(anyString());
    }

    @Test
    void viewDocsLoggedIn() throws Exception {
        when(jwtTokenUtil.validateToken(anyString())).thenReturn(true);

        mockMvc.perform(get("/documents").header("Authorization", "Bearer valid_token")) //
                .andExpect(status().isOk())
                .andExpect(view().name("documents"));

        verify(jwtTokenUtil).validateToken(anyString());
    }

    @Test
    void viewDocsNotLoggedIn() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        mockMvc.perform(get("/documents"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/logini"));

        verify(jwtTokenUtil, never()).validateToken(anyString());
    }

    @Test
    void signupPage() throws Exception {
        mockMvc.perform(get("/registeri").header("Authorization", "Bearer valid_token")) //
                .andExpect(status().isOk())
                .andExpect(view().name("signup"));
    }

    @Test
    void signLoggedIn() throws Exception {
        when(jwtTokenUtil.validateToken(anyString())).thenReturn(true);

        mockMvc.perform(get("/sign").header("Authorization", "Bearer valid_token")) //
                .andExpect(status().isOk())
                .andExpect(view().name("sign"));

        verify(jwtTokenUtil).validateToken(anyString());
    }

    @Test
    void signNotLoggedIn() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        mockMvc.perform(get("/sign"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(jwtTokenUtil, never()).validateToken(anyString());
    }

    @Test
    void checkAuthStatus() {
    }

    @Test
    void extractToken() {
    }
}