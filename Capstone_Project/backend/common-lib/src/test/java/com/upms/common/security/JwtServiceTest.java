package com.upms.common.security;

import com.upms.common.enums.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String SECRET = "UPMS-Test-Secret-Key-At-Least-32-Bytes-Long-2026!";

    @Test
    void generatesAndValidatesAccessToken() {
        JwtService jwt = new JwtService(SECRET, 60_000, 300_000);
        String token = jwt.generateAccessToken(42L, "aarav@upms.edu", "Aarav Sharma", Role.STUDENT);

        assertTrue(jwt.isValid(token));
        assertTrue(jwt.isAccessToken(token));

        UserPrincipal principal = jwt.extractPrincipal(token);
        assertEquals(42L, principal.getUserId());
        assertEquals("aarav@upms.edu", principal.getEmail());
        assertEquals("Aarav Sharma", principal.getFullName());
        assertEquals(Role.STUDENT, principal.getRole());
        assertTrue(principal.hasRole(Role.STUDENT));
        assertFalse(principal.hasRole(Role.ADMIN));
    }

    @Test
    void rejectsRefreshTokenAsAccessToken() {
        JwtService jwt = new JwtService(SECRET, 60_000, 300_000);
        String refresh = jwt.generateRefreshToken(42L, "aarav@upms.edu");

        assertTrue(jwt.isValid(refresh));
        assertFalse(jwt.isAccessToken(refresh));
    }

    @Test
    void rejectsShortSecret() {
        assertThrows(IllegalArgumentException.class, () -> new JwtService("too-short", 60_000, 300_000));
    }

    @Test
    void rejectsTamperedToken() {
        JwtService jwt = new JwtService(SECRET, 60_000, 300_000);
        String token = jwt.generateAccessToken(1L, "admin@upms.edu", "Admin", Role.ADMIN);
        assertFalse(jwt.isValid(token + "tampered"));
    }
}
