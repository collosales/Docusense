package com.doc.docusense.util;

import com.doc.docusense.service.UserService;
import com.fasterxml.jackson.core.ObjectCodec;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;



@Component
public class JwtTokenUtil {

    private final static SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    private final static long EXPIRATION_TIME = 86400000;   // 24 hours (in milliseconds)
    private ObjectCodec mapper;
    private UserService userDetailsService;

    private final static Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    /**
     * generate a token with an email
     * @param email - string
     * @return token
     */
    public static String generateToken(String email) {
        return Jwts.builder()
            .setSubject(email)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
            .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
            .compact();
    }

    /**
     * validated the token
     * @param token - string
     * @return true if not expired nor blacklisted token
     */
    public static boolean validateToken(String token) {
        return !isTokenBlacklisted(token) && !isTokenExpired(token);
    }

    /**
     * give true if token is blacklisted
     * @param token - string
     * @return true if token is blacklisted
     */
    public static boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }

    /**
     * invalidates the token
     * @param token - string
     */
    public static void invalidateToken(String token) {
        if (token != null && !token.isEmpty()) {
            blacklistedTokens.add(token);
            System.out.println("DEBUG: Token added to blacklist");
        }
    }

    /**
     * extract email from the token
     */
    public static String extractEmail(String token) {
        JwtParser jwtParser = Jwts.parserBuilder()
            .setSigningKey(SECRET_KEY)
            .build();

        return jwtParser.parseClaimsJws(token)
            .getBody()
            .getSubject();
    }

    /**
     * true if token is expired
     */
    private static boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * extract expiration of token
     */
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

    /**
     * clean up the expired token and run it every day
     */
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