package org.example;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserSessionCacheTest {
    private final UserSessionCache userSessionCache = new UserSessionCache();

    @Test
    void onlyTheMatchingUnexpiredCachedSessionIsActive() {
        userSessionCache.cache("session-1", "recruiter@example.com", Instant.now().plusSeconds(60));

        assertTrue(userSessionCache.isActive("session-1", "recruiter@example.com"));
        assertFalse(userSessionCache.isActive("session-1", "another@example.com"));
        assertFalse(userSessionCache.isActive("missing-session", "recruiter@example.com"));
    }

    @Test
    void expiredAndInvalidatedSessionsAreRejected() {
        userSessionCache.cache("expired-session", "recruiter@example.com", Instant.now().minusSeconds(1));
        userSessionCache.cache("revoked-session", "recruiter@example.com", Instant.now().plusSeconds(60));

        assertFalse(userSessionCache.isActive("expired-session", "recruiter@example.com"));

        userSessionCache.invalidate("revoked-session");
        assertFalse(userSessionCache.isActive("revoked-session", "recruiter@example.com"));
    }
}
