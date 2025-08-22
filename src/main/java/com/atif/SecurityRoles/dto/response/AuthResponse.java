package com.atif.SecurityRoles.dto.response;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        long expiresInSeconds
) {
}