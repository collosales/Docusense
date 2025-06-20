package com.doc.docusense.controller;

import com.doc.docusense.commons.User;
import com.doc.docusense.service.NotificationService;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class HtmlControllerTest {

    private MockMvc mockMvc;
    @InjectMocks
    private HtmlController htmlController;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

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
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("admin@docusense.com");

        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any(HttpServletRequest.class)))
                    .thenReturn("token");

            mockedStatic.when(() -> JwtTokenUtil.extractEmail("token"))
                    .thenReturn("admin@docusense.com");

            // Optional: if isUserLoggedIn uses validateToken
            mockedStatic.when(() -> JwtTokenUtil.validateToken("token"))
                    .thenReturn(true);

            when(userService.findByEmail("admin@docusense.com"))
                    .thenReturn(Optional.of(mockUser));

            when(notificationService.countUnread(1L)).thenReturn(3L);

            mockMvc.perform(get("/dashboard")
                            .header("Authorization", "Bearer valid_token"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("dashboard"))
                    .andExpect(model().attribute("unreadCount", 3L));
        }
    }

    @Test
    void homeNotLoggedIn() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/logini"));


    }

    @Test
    void homeException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenThrow(new NoSuchElementException());
            mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                    .build();
            mockMvc.perform(get("/dashboard").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/logini"));
        }
    }

    @Test
    void versions() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn("token");
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenReturn(true);
            mockMvc.perform(get("/versions").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("versions"));

        }
    }

    @Test
    void versionsNotLoggedIn() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        mockMvc.perform(get("/versions"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/logini"));


    }

    @Test
    void versionsException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenThrow(new NoSuchElementException());
            mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                    .build();
            mockMvc.perform(get("/versions").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/logini"));
        }
    }

    @Test
    void loginPageNotLoggedIn() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenReturn(false);
            mockMvc.perform(get("/logini").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("login"));
        }
    }

    @Test
    void loginPageLoggedIn() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn("token");
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenReturn(true);
            mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                    .build();

            mockMvc.perform(get("/logini").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(view().name("redirect:/dashboard"));
        }

    }

    @Test
    void viewDocsLoggedIn() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn("token");
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenReturn(true);
            mockMvc.perform(get("/documents").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("documents"));
        }

    }

    @Test
    void viewDocsNotLoggedIn() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        mockMvc.perform(get("/documents"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/logini"));


    }

    @Test
    void signupPage() throws Exception {
        mockMvc.perform(get("/registeri").header("Authorization", "Bearer valid_token"))
                .andExpect(status().isOk())
                .andExpect(view().name("signup"));
    }

    @Test
    void signLoggedIn() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn("token");
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenReturn(true);
            mockMvc.perform(get("/sign").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("sign"));
        }

    }

    @Test
    void signNotLoggedIn() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(htmlController)
                .build();
        mockMvc.perform(get("/sign"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));


    }

    @Test
    void checkAuthStatus() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn("token");
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenReturn(true);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                     .thenReturn("harshm1624@gmail.com");

            mockMvc.perform(get("/api/auth/status").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.authenticated").value(true))
                    .andExpect(jsonPath("$.email").value("harshm1624@gmail.com"));


        }
    }

    @Test
    void checkAuthStatusNotAuth() throws Exception {
        String s = null;

        mockMvc.perform(get("/api/auth/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.email").value(s));
    }

    @Test
    void checkAuthStatusException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
                    .thenReturn("token");
            mockedStatic.when(() -> JwtTokenUtil.validateToken(Mockito.anyString()))
                    .thenReturn(true);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                    .thenThrow(new NoSuchElementException());

            String s = null;

            mockMvc.perform(get("/api/auth/status").header("Authorization", "Bearer valid_token"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.email").value(s));
        }
    }
}