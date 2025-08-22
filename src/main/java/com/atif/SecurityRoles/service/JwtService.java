package com.atif.SecurityRoles.service;


import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {
    private final Key accessKey;   // 256-bit secret
    private final Key refreshKey;  // separate key for refresh
    private final long accessTtlSeconds;
    private final long refreshTtlSeconds;

    public JwtService() {
        // In prod, inject via AppProperties; using defaults here for brevity
        this.accessKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        this.refreshKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        this.accessTtlSeconds = 15 * 60; // 15 minutes
        this.refreshTtlSeconds = 7 * 24 * 3600; // 7 days
    }

    public String generateAccess(String subject, Map<String, List<String>> claims) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(subject)
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTtlSeconds)))
                .signWith(accessKey)
                .compact();
    }

    public String generateRefresh(String subject) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(subject)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(refreshTtlSeconds)))
                .signWith(refreshKey)
                .compact();
    }

    public Jws<Claims> parseAccess(String token) { return Jwts.parser().verifyWith((SecretKey) accessKey).build().parseSignedClaims(token); }
    public Jws<Claims> parseRefresh(String token) { return Jwts.parser().verifyWith((SecretKey) refreshKey).build().parseSignedClaims(token); }
    public long getAccessTtlSeconds() { return accessTtlSeconds; }
}