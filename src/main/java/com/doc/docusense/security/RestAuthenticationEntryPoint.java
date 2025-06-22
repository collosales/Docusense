package com.doc.docusense.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(RestAuthenticationEntryPoint.class);

    /**
     * Handles authentication failures by sending an appropriate response
     * @param request       the HttpServletRequest
     * @param response      the HttpServletResponse
     * @param authException the exception thrown due to an authentication failure
     * @throws IOException if an input or output error occurs
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        String requestPath = request.getRequestURI();
        logger.error("Authentication error at {}: {}", requestPath, authException.getMessage());

        // Only return JSON for API endpoints
        if (requestPath.startsWith("/api/")) {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Authentication required");
            errorResponse.put("error", authException.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("path", requestPath);

            ObjectMapper mapper = new ObjectMapper();
            response.getWriter().write(mapper.writeValueAsString(errorResponse));
        } else {
            // For web pages, redirect to login
            response.sendRedirect("/logini");
        }
    }
}