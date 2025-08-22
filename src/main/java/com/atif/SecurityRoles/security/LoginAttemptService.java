package com.atif.SecurityRoles.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_SECONDS = 15 * 60; // 15 minutes

    private static class Entry { int attempts; Instant lockUntil; }
    private final Map<String, Entry> attempts = new ConcurrentHashMap<>();

    public boolean isLocked(String email) {
        var e = attempts.get(email);
        return e != null && e.lockUntil != null && e.lockUntil.isAfter(Instant.now());
    }

    public void onSuccess(String email) { attempts.remove(email); }

    public void onFailure(String email) {
        var e = attempts.computeIfAbsent(email, k -> new Entry());
        if (++e.attempts >= MAX_ATTEMPTS) {
            e.lockUntil = Instant.now().plusSeconds(LOCK_SECONDS);
            e.attempts = 0;
        }
    }
}