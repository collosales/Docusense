package com.doc.docusense.security;

import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.io.IOException;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtTokenUtil jwtTokenUtil;

    @Mock
    private UserService userService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        userDetails = new User("test@example.com", "password",
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    void doFilterInternal_publicEndpoint_login_shouldSkipJwtProcessing2() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/users/login");
        when(request.getMethod()).thenReturn("POST");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_register_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/users/register");
        when(request.getMethod()).thenReturn("POST");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_verify_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/users/verify");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_authStatus_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/users/auth-status");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_signPath_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/sign/document");
        when(request.getMethod()).thenReturn("POST");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_error_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/error");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_h2Console_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/h2-console/login");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_rootPath_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_login_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/login");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_logini_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/logini");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_registeri_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/registeri");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_css_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/css/style.css");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_images_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/images/logo.png");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_webjars_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/webjars/bootstrap/css/bootstrap.css");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_publicEndpoint_jsFiles_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/app.js");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_nonApiEndpoint_shouldSkipJwtProcessing() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/dashboard");
        when(request.getMethod()).thenReturn("GET");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_apiEndpoint_noBearerToken_shouldProceedWithoutAuthentication() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/protected");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn(null);

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }

    @Test
    void doFilterInternal_apiEndpoint_invalidAuthHeader_shouldProceedWithoutAuthentication() throws ServletException, IOException {
        // Given
        when(request.getRequestURI()).thenReturn("/api/protected");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn("Basic dGVzdA==");

        // When
        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        // Then
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtTokenUtil);
        verifyNoInteractions(userService);
    }
}