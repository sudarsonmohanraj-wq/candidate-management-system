package org.example;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class UserSessionCache {
    private final ConcurrentMap<String, CachedSession> sessions = new ConcurrentHashMap<>();

    public void cache(String sessionId, String email, Instant expiresAt) {
        sessions.put(sessionId, new CachedSession(email, expiresAt));
    }

    public boolean isActive(String sessionId, String email) {
        CachedSession session = sessions.get(sessionId);
        if (session == null) {
            return false;
        }
        if (!session.expiresAt().isAfter(Instant.now())) {
            sessions.remove(sessionId, session);
            return false;
        }
        return session.email().equals(email);
    }

    public void invalidate(String sessionId) {
        sessions.remove(sessionId);
    }

    @Scheduled(fixedDelayString = "${auth.session-cache-cleanup-ms:60000}")
    public void removeExpiredSessions() {
        Instant now = Instant.now();
        sessions.entrySet().removeIf(entry -> !entry.getValue().expiresAt().isAfter(now));
    }

    private record CachedSession(String email, Instant expiresAt) {
    }
}
