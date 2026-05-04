package com.example.backend.util;

import com.example.backend.config.JwtConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @Mock
    private JwtConfig jwtConfig;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(jwtConfig.getSecretKey()).thenReturn("test-secret-key-with-enough-length-for-hs512-algorithm-must-be-64-bytes-minimum");
        when(jwtConfig.getExpirationTime()).thenReturn(3600000L);
        jwtUtil = new JwtUtil(jwtConfig);
    }

    @Test
    void testGenerateToken() {
        String token = jwtUtil.generateToken("testuser", "老人用户");
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractUsername() {
        String token = jwtUtil.generateToken("testuser", "老人用户");
        String username = jwtUtil.extractUsername(token);
        assertEquals("testuser", username);
    }

    @Test
    void testExtractRole() {
        String token = jwtUtil.generateToken("testuser", "老人用户");
        String role = jwtUtil.extractRole(token);
        assertEquals("老人用户", role);
    }

    @Test
    void testValidateToken() {
        String token = jwtUtil.generateToken("testuser", "老人用户");
        boolean isValid = jwtUtil.validateToken(token, "testuser");
        assertTrue(isValid);
    }

    @Test
    void testInvalidToken() {
        String token = jwtUtil.generateToken("testuser", "老人用户");
        boolean isValid = jwtUtil.validateToken(token, "otheruser");
        assertFalse(isValid);
    }
}
