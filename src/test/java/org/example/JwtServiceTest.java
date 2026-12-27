package org.example;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {
    private final JwtService jwtService = new JwtService(
            "test-signing-key-with-at-least-thirty-two-bytes",
            3_600_000
    );

    @Test
    void generatedTokenContainsEmailSubject() {
        String token = jwtService.generateToken("recruiter@example.com", "active-session");

        assertEquals("recruiter@example.com", jwtService.extractEmail(token));
        assertEquals("active-session", jwtService.extractSessionId(token));
    }

    @Test
    void modifiedTokenIsRejected() {
        String[] parts = jwtService.generateToken("recruiter@example.com", "active-session").split("\\.");
        String replacement = parts[1].charAt(0) == 'a' ? "b" : "a";
        String tamperedToken = parts[0] + "." + replacement + parts[1].substring(1) + "." + parts[2];

        assertThrows(JwtException.class, () -> jwtService.extractEmail(tamperedToken));
    }
}
