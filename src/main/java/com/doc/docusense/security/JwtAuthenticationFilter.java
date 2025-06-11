package com.doc.docusense.security;

import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private UserService userService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        logger.debug("JWT Filter processing: {} {}", method, requestPath);

        // Skip JWT processing for public endpoints and web pages
        if (isPublicEndpoint(requestPath)) {
            logger.debug("Skipping JWT processing for public endpoint: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        // Only process API endpoints for JWT
        if (!requestPath.startsWith("/api/")) {
            logger.debug("Skipping JWT processing for non-API endpoint: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String email = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                email = jwtTokenUtil.extractEmail(token);
                logger.debug("Extracted email from JWT: {}", email);
            } catch (Exception e) {
                logger.error("Error extracting email from JWT token: {}", e.getMessage());
            }
        } else {
            logger.debug("No Bearer token found in Authorization header for API endpoint: {}", requestPath);
        }

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = userService.loadUserByUsername(email);

                if (jwtTokenUtil.validateToken(token)) {
                    UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    logger.debug("Successfully authenticated user: {} with authorities: {}",
                        email, userDetails.getAuthorities());
                } else {
                    logger.warn("Invalid JWT token for user: {}", email);
                }
            } catch (Exception e) {
                logger.error("Error authenticating user {}: {}", email, e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublicEndpoint(String path) {
        return path.equals("/api/users/login") ||
            path.equals("/api/users/register") ||
            path.equals("/api/users/verify") ||
            path.equals("/api/users/auth-status") ||
            path.startsWith("/api/sign/") ||
            path.startsWith("/error") ||
            path.startsWith("/h2-console") ||
            // Web pages and static resources
            path.equals("/") ||
            path.equals("/login") ||
            path.equals("/logini") ||
            path.equals("/registeri") ||
            path.startsWith("/css/") ||
            path.startsWith("/images/") ||
            path.startsWith("/webjars/") ||
            path.endsWith(".js");
    }
}