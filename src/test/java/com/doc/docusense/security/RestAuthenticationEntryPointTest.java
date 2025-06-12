package com.doc.docusense.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.AuthenticationException;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Test class for RestAuthenticationEntryPoint to ensure it correctly handles
 * authentication failures by returning JSON for API requests and
 * redirecting for non-API requests.
 */
@ExtendWith(MockitoExtension.class) // Enables Mockito annotations for JUnit 5
class RestAuthenticationEntryPointTest {

    @InjectMocks // Automatically injects mocks into this instance
    private RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Mock // Creates a mock HttpServletRequest object
    private HttpServletRequest request;
    @Mock // Creates a mock HttpServletResponse object
    private HttpServletResponse response;
    @Mock // Creates a mock PrintWriter object. This is essential for verification.
    private PrintWriter printWriter;

    private ObjectMapper objectMapper; // Used to parse the JSON response body
    private StringWriter stringWriter; // Used to capture the output written to the mock PrintWriter

    /**
     * Set up common mocks and configurations before each test method.
     * This method ensures the ObjectMapper and StringWriter are initialized,
     * and the mock HttpServletResponse is configured to return the mock PrintWriter,
     * which in turn captures its output to the StringWriter.
     *
     * @throws IOException if there's an issue with I/O operations (though rare in mocks)
     */
    @BeforeEach
    void setUp() throws IOException {
        objectMapper = new ObjectMapper(); // Initialize the JSON object mapper

        stringWriter = new StringWriter(); // Initialize the real StringWriter for capturing output

        // Configure the mock HttpServletResponse to return our mock PrintWriter
        // when its getWriter() method is called.
        // This stubbing IS used by the API test, but NOT by the non-API test.
        // Therefore, we mark it as lenient to avoid UnnecessaryStubbingException.
        lenient().when(response.getWriter()).thenReturn(printWriter);

        // Configure the mock PrintWriter to delegate its 'write' calls to the real StringWriter.
        // This is crucial for capturing the content that the handler writes.
        // This stubbing IS used by the API test, but NOT by the non-API test.
        // Therefore, we mark it as lenient.
        lenient().doAnswer(invocation -> {
            // Get the argument passed to the write(String) method
            stringWriter.write(invocation.getArgument(0, String.class));
            return null; // The write method has a void return type
        }).when(printWriter).write(anyString()); // Apply this behavior to any String argument

        // The following stubbings were already removed because they weren't used by *any* test.
        // Now, we specifically mark the ones that *are* used by *some* tests but not others as lenient.
    }

    /**
     * Test case to verify that when an authentication exception occurs for an API path,
     * the entry point returns a 401 Unauthorized status with a JSON error response.
     *
     * @throws IOException if an I/O error occurs during mocking or handling
     */
    @Test
    @DisplayName("Should handle authentication failure for API path and return JSON 401")
    void commence_ApiRequest_ReturnsUnauthorizedJson() throws IOException {
        // Given
        String apiPath = "/api/users/profile";
        String authErrorMessage = "Full authentication is required to access this resource";
        AuthenticationException authException = new AuthenticationException(authErrorMessage) {}; // Anonymous class for mock

        // Configure the mock request to return an API path
        when(request.getRequestURI()).thenReturn(apiPath);

        // When
        // Call the entry point's commence method with the mocked request, response, and exception
        restAuthenticationEntryPoint.commence(request, response, authException);

        // Then
        // Verify that the response's content type, character encoding, and status are set correctly for JSON
        verify(response).setContentType("application/json");
        verify(response).setCharacterEncoding("UTF-8");
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        // Verify that the write method was called on the mock PrintWriter at least once
        verify(printWriter).write(anyString());

        // Get the captured JSON string from the StringWriter
        String responseJson = stringWriter.toString();

        // Parse the JSON response into a Map to easily assert its contents
        Map<String, Object> errorResponse = objectMapper.readValue(responseJson, Map.class);

        // Assert that the JSON response contains the expected fields and values
        assertThat(errorResponse)
            .hasEntrySatisfying("success", success -> assertThat(success).isEqualTo(false))
            .hasEntrySatisfying("message", message -> assertThat(message).isEqualTo("Authentication required"))
            .hasEntrySatisfying("error", error -> assertThat(error).isEqualTo(authErrorMessage))
            .hasEntrySatisfying("path", path -> assertThat(path).isEqualTo(apiPath))
            .containsKey("timestamp"); // Assert that timestamp key exists (value is dynamic)

        // Ensure no redirect occurred for API paths
        verify(response, never()).sendRedirect(anyString());
    }

    /**
     * Test case to verify that when an authentication exception occurs for a non-API path,
     * the entry point redirects to the login page.
     *
     * @throws IOException if an I/O error occurs during mocking or handling
     */
    @Test
    @DisplayName("Should handle authentication failure for non-API path and redirect to login page")
    void commence_NonApiRequest_RedirectsToLoginPage() throws IOException {
        // Given
        String nonApiPath = "/home";
        String authErrorMessage = "User not logged in";
        AuthenticationException authException = new AuthenticationException(authErrorMessage) {}; // Anonymous class for mock

        // Configure the mock request to return a non-API path
        when(request.getRequestURI()).thenReturn(nonApiPath);

        // When
        // Call the entry point's commence method
        restAuthenticationEntryPoint.commence(request, response, authException);

        // Then
        // Verify that no JSON-related methods were called on the response
        verify(response, never()).setContentType(anyString());
        verify(response, never()).setCharacterEncoding(anyString());
        verify(response, never()).setStatus(anyInt());
        verify(response, never()).getWriter(); // getWriter should not be called for a redirect

        // Verify that a redirect occurred to the specified login page
        verify(response).sendRedirect("/logini");
    }
}