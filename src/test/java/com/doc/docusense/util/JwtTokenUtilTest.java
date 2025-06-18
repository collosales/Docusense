package com.doc.docusense.util;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenUtilTest {

    @Test
    void testValidateToken() {
        assertTrue(JwtTokenUtil.validateToken(JwtTokenUtil.generateToken("harshm1624@gmail.com")));
        JwtTokenUtil.invalidateToken("hallo");
        JwtTokenUtil.invalidateToken(null);
        assertFalse(JwtTokenUtil.validateToken("hallo"));
    }

    @Test
    void extractToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("GET");
        request.setRequestURI("/some/path");
        request.addHeader("Authorization", "Bearer token123");
        assertEquals("token123", JwtTokenUtil.extractToken(request));
    }
}