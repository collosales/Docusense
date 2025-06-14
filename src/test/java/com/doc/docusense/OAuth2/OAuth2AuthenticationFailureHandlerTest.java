package com.doc.docusense.OAuth2;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.web.util.UriComponentsBuilder; // Still used for conceptual understanding if not for direct parsing

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URI; // Still used for conceptual understanding if not for direct parsing
import java.util.Map; // Still used for conceptual understanding if not for direct parsing

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OAuth2AuthenticationFailureHandlerTest {

    private OAuth2AuthenticationFailureHandler handler;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private AuthenticationException exception;

    @Mock
    private RedirectStrategy redirectStrategy;

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() {
        handler = new OAuth2AuthenticationFailureHandler() {
            @Override
            protected RedirectStrategy getRedirectStrategy() {
                return redirectStrategy;
            }
        };

        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void restoreStreams() {
        System.setOut(originalOut);
    }

    @Test
    @DisplayName("Should redirect to /logini with error and message on authentication failure")
    void onAuthenticationFailure_shouldRedirectWithErrorAndMessage() throws IOException, ServletException {
        // Arrange
        String errorMessage = "Your account is not active.";
        when(exception.getLocalizedMessage()).thenReturn(errorMessage);

        // Act
        handler.onAuthenticationFailure(request, response, exception);

        // Assert

        // 1. Verify the debug print statement
        String expectedDebugOutput = "DEBUG: OAuth2 login failed: " + errorMessage;
        assertThat(outContent.toString()).contains(expectedDebugOutput);

        // 2. Verify sendRedirect was called and capture the targetUrl
        ArgumentCaptor<String> targetUrlCaptor = ArgumentCaptor.forClass(String.class);
        verify(redirectStrategy, times(1)).sendRedirect(eq(request), eq(response), targetUrlCaptor.capture());

        String capturedTargetUrl = targetUrlCaptor.getValue();

        String expectedTargetUrl = "/logini?error=oauth2_error&message=" + errorMessage;
        assertThat(capturedTargetUrl).isEqualTo(expectedTargetUrl);
    }

    @Test
    @DisplayName("Should handle null localized message from exception gracefully")
    void onAuthenticationFailure_nullLocalizedMessage_shouldHandleGracefully() throws IOException, ServletException {
        // Arrange
        when(exception.getLocalizedMessage()).thenReturn(null);

        // Act
        handler.onAuthenticationFailure(request, response, exception);

        // Assert
        String expectedDebugOutput = "DEBUG: OAuth2 login failed: null";
        assertThat(outContent.toString()).contains(expectedDebugOutput);

        ArgumentCaptor<String> targetUrlCaptor = ArgumentCaptor.forClass(String.class);
        verify(redirectStrategy, times(1)).sendRedirect(eq(request), eq(response), targetUrlCaptor.capture());

        String capturedTargetUrl = targetUrlCaptor.getValue();

        // UriComponentsBuilder.queryParam("message", null) typically results in just "&message"
        String expectedTargetUrl = "/logini?error=oauth2_error&message";
        assertThat(capturedTargetUrl).isEqualTo(expectedTargetUrl);
    }
}