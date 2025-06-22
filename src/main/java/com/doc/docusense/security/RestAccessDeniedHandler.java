package com.doc.docusense.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger logger = LoggerFactory.getLogger(RestAccessDeniedHandler.class);

    /**
     * Handles access denied exceptions by sending an appropriate response.
     * @param request                the HttpServletRequest
     * @param response               the HttpServletResponse
     * @param accessDeniedException  the exception thrown due to access denied
     * @throws IOException if an input or output error occurs
     */
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        String requestPath = request.getRequestURI();
        logger.error("Access denied at {}: {}", requestPath, accessDeniedException.getMessage());

        // Only return JSON for API endpoints
        if (requestPath.startsWith("/api/")) {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Access denied - insufficient privileges");
            errorResponse.put("error", accessDeniedException.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("path", requestPath);

            ObjectMapper mapper = new ObjectMapper();
            response.getWriter().write(mapper.writeValueAsString(errorResponse));
        } else {
            // For web pages, redirect to access denied page or login
            response.sendRedirect("/logini?error=access_denied");
        }
    }
}