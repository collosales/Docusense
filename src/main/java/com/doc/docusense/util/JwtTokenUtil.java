package com.doc.docusense.util;

import com.doc.docusense.service.UserService;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.ObjectCodec;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.SecretKey;

import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;



@Component
public class JwtTokenUtil {

    private final static SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    private final static long EXPIRATION_TIME = 86400000;   // 24 hours (in milliseconds)
    private ObjectCodec mapper;
    private UserService userDetailsService;

    private final static Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    public static String generateToken(String email) {
        return Jwts.builder()
            .setSubject(email)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
            .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
            .compact();
    }

    public static boolean validateToken(String token) {
        return !isTokenBlacklisted(token) && !isTokenExpired(token);
    }

    public static boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }

    public static void invalidateToken(String token) {
        if (token != null && !token.isEmpty()) {
            blacklistedTokens.add(token);
            System.out.println("DEBUG: Token added to blacklist");
        }
    }

    public static String extractEmail(String token) {
        JwtParser jwtParser = Jwts.parserBuilder()
            .setSigningKey(SECRET_KEY)
            .build();

        return jwtParser.parseClaimsJws(token)
            .getBody()
            .getSubject();
    }

    private static boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private static Date extractExpiration(String token) {
        JwtParser jwtParser = Jwts.parserBuilder()
            .setSigningKey(SECRET_KEY)
            .build();

        return jwtParser.parseClaimsJws(token)
            .getBody()
            .getExpiration();
    }

    /**
     * Extracts the JWT token from the HTTP request.
     * Checks in order: Authorization header, cookies, and request parameter.
     * @param request HttpServletRequest containing the JWT token
     * @return the extracted JWT token if present, otherwise null
     */
    public static String extractToken(HttpServletRequest request) {
        System.out.println("DEBUG: Extracting token from request");

        // 1. Try Authorization header first (most common)
        String authHeader = request.getHeader("Authorization");
        System.out.println("DEBUG: Authorization header: " + authHeader);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            System.out.println("DEBUG: Token found in Authorization header");
            return token;
        }

        // 2. Try cookies as fallback
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            System.out.println("DEBUG: Checking " + cookies.length + " cookies");
            for (Cookie cookie : cookies) {
                System.out.println("DEBUG: Cookie - name: " + cookie.getName() + ", value present: " + (cookie.getValue() != null));
                if ("jwt_token".equals(cookie.getName()) && cookie.getValue() != null) {
                    System.out.println("DEBUG: Token found in cookie");
                    return cookie.getValue();
                }
            }
        } else {
            System.out.println("DEBUG: No cookies present");
        }

        System.out.println("DEBUG: No token found in request");
        return null;
    }

    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {

        String username = null;
        String jwt = JwtTokenUtil.extractToken(request); // Use static method from JwtTokenUtil

        if (jwt != null) {
            try {
                username = JwtTokenUtil.extractEmail(jwt); // Use static method from JwtTokenUtil
            } catch (ExpiredJwtException e) {
                System.out.println("JWT Token has expired in filter: " + e.getMessage());
                // Let the chain continue, AuthenticationEntryPoint will handle the 401
            } catch (SignatureException e) {
                System.out.println("Invalid JWT Signature in filter: " + e.getMessage());
                // Let the chain continue, AuthenticationEntryPoint will handle the 401
            } catch (Exception e) {
                System.out.println("Error parsing JWT in filter: " + e.getMessage());
                // Let the chain continue, AuthenticationEntryPoint will handle the 401
            }
        }

        // If username is found and no authentication is set in SecurityContext
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = null;
            try {
                userDetails = this.userDetailsService.loadUserByUsername(username);
            } catch (Exception e) {
                System.out.println("Error loading user details for " + username + " during filter: " + e.getMessage());
            }

            // Validate the token using the injected JwtTokenUtil instance
            if (userDetails != null && this.validateToken(jwt)) {
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                usernamePasswordAuthenticationToken
                    .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
            }
        }
        chain.doFilter(request, response);
    }

    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("success", false);
        errorDetails.put("message", "Unauthorized: " + authException.getMessage());
        errorDetails.put("path", request.getRequestURI());
        errorDetails.put("timestamp", System.currentTimeMillis());

        mapper.writeValue((JsonGenerator) response, errorDetails);
    }

    @Scheduled(fixedRate = 3600000 * 24) // Run every day
    public void cleanupExpiredTokens() {
        blacklistedTokens.removeIf(token -> {
            try {
                return isTokenExpired(token);
            } catch (Exception e) {
                // If we can't parse the token, assume it's invalid and remove it
                return true;
            }
        });
        System.out.println("DEBUG: Cleaned up expired tokens from blacklist");
    }
}