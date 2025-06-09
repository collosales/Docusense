package com.doc.docusense.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.crypto.SecretKey;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;



@Component
public class JwtTokenUtil {

    private final static SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    private final static long EXPIRATION_TIME = 86400000;   // 24 hours (in milliseconds)

    private final static Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    public static String generateToken(String email) {
        return Jwts.builder()
            .setSubject(email)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
            .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
            .compact();
    }

    public boolean validateToken(String token) {
        return !isTokenBlacklisted(token) && !isTokenExpired(token);
    }

    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }

    public void invalidateToken(String token) {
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

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        JwtParser jwtParser = Jwts.parserBuilder()
            .setSigningKey(SECRET_KEY)
            .build();

        return jwtParser.parseClaimsJws(token)
            .getBody()
            .getExpiration();
    }

    // Make this method non-static and add debugging
    public static String extractToken(HttpServletRequest request) {
        System.out.println("DEBUG: Extracting token from request");

        // Try to get token from Authorization header first (Bearer token)
        String authHeader = request.getHeader("Authorization");
        System.out.println("DEBUG: Authorization header: " + authHeader);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            System.out.println("DEBUG: Found Bearer token: " + (token != null ? "YES" : "NO"));
            return token;
        }

        // Try to get token from cookie
        Cookie[] cookies = request.getCookies();
        System.out.println("DEBUG: Cookies available: " + (cookies != null ? cookies.length : 0));
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                System.out.println("DEBUG: Cookie - Name: " + cookie.getName() + ", Value: " +
                    (cookie.getValue() != null && !cookie.getValue().isEmpty() ? "HAS_VALUE" : "EMPTY"));
                if ("jwt_token".equals(cookie.getName()) || "token".equals(cookie.getName())) {
                    String token = cookie.getValue();
                    System.out.println(
                        "DEBUG: Found JWT cookie token: " + (token != null && !token.isEmpty() ? "YES" : "NO"));
                    return token;
                }
            }
        }

        // Try to get token from request parameter (for specific use cases)
        String tokenParam = request.getParameter("token");
        System.out.println("DEBUG: Token parameter: " + (tokenParam != null ? "HAS_VALUE" : "NULL"));
        if (tokenParam != null && !tokenParam.isEmpty()) {
            return tokenParam;
        }

        System.out.println("DEBUG: No token found in any location");
        return null;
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
