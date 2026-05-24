package com.otp.util;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.otp.model.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JwtUtilTest {

    @Test
    void generatesAndVerifiesToken() {
        JwtUtil jwtUtil = new JwtUtil("test-secret-key-at-least-32-characters-long", 3600);
        String token = jwtUtil.generateToken("alice", Role.USER);

        DecodedJWT jwt = jwtUtil.verify(token);
        assertEquals("alice", jwtUtil.extractLogin(jwt));
        assertEquals(Role.USER, jwtUtil.extractRole(jwt));
        assertNotNull(jwt.getExpiresAt());
    }
}
