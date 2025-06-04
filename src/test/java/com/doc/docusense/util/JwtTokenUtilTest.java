//package com.doc.docusense.util;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringBootTest
//public class JwtTokenUtilTest {
//
//    @Autowired
//    private JwtTokenUtil jwtTokenUtil;
//
//    @Test
//    public void testValidateToken_withNullToken_shouldReturnFalse() {
//        // Act
//        boolean result = jwtTokenUtil.validateToken(null);
//
//        // Assert
//        assertFalse(result, "validateToken should return false for null token");
//    }
//
//    @Test
//    public void testValidateToken_withEmptyToken_shouldReturnFalse() {
//        // Act
//        boolean result = jwtTokenUtil.validateToken("");
//
//        // Assert
//        assertFalse(result, "validateToken should return false for empty token");
//    }
//
//    @Test
//    public void testValidateToken_withValidToken_shouldReturnTrue() {
//        // Arrange
//        String validToken = JwtTokenUtil.generateToken("test@example.com");
//
//        // Act
//        boolean result = jwtTokenUtil.validateToken(validToken);
//
//        // Assert
//        assertTrue(result, "validateToken should return true for valid token");
//    }
//
//    @Test
//    public void testExtractEmail_withNullToken_shouldReturnNull() {
//        // Act
//        String result = jwtTokenUtil.extractEmail(null);
//
//        // Assert
//        assertNull(result, "extractEmail should return null for null token");
//    }
//
//    @Test
//    public void testExtractEmail_withEmptyToken_shouldReturnNull() {
//        // Act
//        String result = jwtTokenUtil.extractEmail("");
//
//        // Assert
//        assertNull(result, "extractEmail should return null for empty token");
//    }
//
//    @Test
//    public void testExtractEmail_withValidToken_shouldReturnEmail() {
//        // Arrange
//        String email = "test@example.com";
//        String validToken = JwtTokenUtil.generateToken(email);
//
//        // Act
//        String result = jwtTokenUtil.extractEmail(validToken);
//
//        // Assert
//        assertEquals(email, result, "extractEmail should return the correct email for valid token");
//    }
//}