package com.doc.docusense.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Enables Mockito annotations
class RestAccessDeniedHandlerTest {

    @InjectMocks // Injects mocks into this instance
    private RestAccessDeniedHandler restAccessDeniedHandler;

    @Mock // Creates mock objects
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;

    private ObjectMapper objectMapper; // For parsing the JSON response

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        // No need to mock printWriter directly in setUp, it'll be created per test
    }

    @Test
    @DisplayName("Should handle access denied for API path and return JSON 403")
    void handle_ApiRequest_ReturnsForbiddenJson() throws Exception { // Changed to Exception for broader catch
        // Given
        String apiPath = "/api/documents/sensitive";
        String errorMessage = "User does not have required role.";
        AccessDeniedException accessDeniedException = new AccessDeniedException(errorMessage);

        when(request.getRequestURI()).thenReturn(apiPath);

        // --- IMPORTANT CHANGE HERE ---
        // Create a StringWriter and PrintWriter specific to this test method
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(printWriter); // Ensure the mock response returns *this* PrintWriter

        // When
        restAccessDeniedHandler.handle(request, response, accessDeniedException);

        // Then
        // Verify response headers and status
        verify(response).setContentType("application/json");
        verify(response).setCharacterEncoding("UTF-8");
        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);

        // Verify that write was called on *our* printWriter
       // verify(printWriter).write(anyString()); // Just verify write was called at least once

        // Capture the full JSON response from the StringWriter
        String responseJson = stringWriter.toString();

        Map<String, Object> errorResponse = objectMapper.readValue(responseJson, Map.class);

        assertThat(errorResponse)
            .hasEntrySatisfying("success", success -> assertThat(success).isEqualTo(false))
            .hasEntrySatisfying("message", message -> assertThat(message).isEqualTo("Access denied - insufficient privileges"))
            .hasEntrySatisfying("error", error -> assertThat(error).isEqualTo(errorMessage))
            .hasEntrySatisfying("path", path -> assertThat(path).isEqualTo(apiPath))
            .containsKey("timestamp"); // Timestamp value will vary, so just check presence
    }

    @Test
    @DisplayName("Should handle access denied for non-API path and redirect to login page")
    void handle_NonApiRequest_RedirectsToLoginPage() throws Exception { // Changed to Exception
        // Given
        String nonApiPath = "/dashboard";
        String errorMessage = "Access denied for non-admin user.";
        AccessDeniedException accessDeniedException = new AccessDeniedException(errorMessage);

        when(request.getRequestURI()).thenReturn(nonApiPath);

        // When
        restAccessDeniedHandler.handle(request, response, accessDeniedException);

        // Then
        // Verify that no content type or status is set for JSON
        verify(response, never()).setContentType(anyString());
        verify(response, never()).setCharacterEncoding(anyString());
        verify(response, never()).setStatus(anyInt());
        verify(response, never()).getWriter(); // Ensure getWriter is not called for redirect

        // Verify redirection
        verify(response).sendRedirect("/logini?error=access_denied");
    }
}