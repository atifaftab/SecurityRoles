package com.atif.SecurityRoles.service;


import com.atif.SecurityRoles.dto.request.AuthRequest;
import com.atif.SecurityRoles.dto.request.RegisterRequest;
import com.atif.SecurityRoles.dto.response.AuthResponse;
import com.atif.SecurityRoles.entity.Role;
import com.atif.SecurityRoles.entity.Token;
import com.atif.SecurityRoles.entity.User;
import com.atif.SecurityRoles.repository.RoleRepository;
import com.atif.SecurityRoles.repository.TokenRepository;
import com.atif.SecurityRoles.repository.UserRepository;
import com.atif.SecurityRoles.security.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final TokenRepository tokens;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttempts;

    public AuthResponse register(RegisterRequest req) {
        if (users.existsByEmail(req.email())) throw new IllegalArgumentException("Email already registered");
        var userRole = roles.findByName("ROLE_USER").orElseGet(() -> roles.save(Role.builder().name("ROLE_USER").build()));
        var u = User.builder()
                .email(req.email())
                .passwordHash(encoder.encode(req.password()))
                .fullName(req.fullName())
                .username(req.username())
                .roles(Set.of(userRole))
                .enabled(true)
                .accountNonLocked(true)
                .build();
        users.save(u);
        return issueTokens(u);
    }

    public AuthResponse registerWithRole(RegisterRequest req, String roleName) {
        if (users.existsByEmail(req.email())) throw new IllegalArgumentException("Email already registered");
        var userRole = roles.findByName("ROLE_ADMIN").orElseGet(() -> roles.save(Role.builder().name("ROLE_ADMIN").build()));
        var u = User.builder()
                .email(req.email())
                .passwordHash(encoder.encode(req.password()))
                .fullName(req.fullName())
                .username(req.username())
                .roles(Set.of(userRole))
                .enabled(true)
                .accountNonLocked(true)
                .build();
        users.save(u);
        return issueTokens(u);
    }

    public AuthResponse login(AuthRequest req) {
        if (loginAttempts.isLocked(req.email()))
            throw new BadCredentialsException("Account temporarily locked due to failed attempts");
        try {
            authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        } catch (BadCredentialsException ex) {
            loginAttempts.onFailure(req.email());
            throw ex;
        }
        var u = users.findByEmail(req.email()).orElseThrow();
        loginAttempts.onSuccess(req.email());
        return issueTokens(u);
    }

    private AuthResponse issueTokens(User u) {
        var claims = Map.of("roles", u.getRoles().stream().map(Role::getName).toList());
        var access = jwtService.generateAccess(u.getEmail(), claims);
        var refresh = jwtService.generateRefresh(u.getEmail());

        // revoke previous refresh tokens (rotate)
        tokens.findAll().stream()
                .filter(t -> t.getUser().getId().equals(u.getId()) && !t.isRevoked())
                .forEach(t -> {
                    t.setRevoked(true);
                    tokens.save(t);
                });

        tokens.save(Token.builder()
                .user(u)
                .refreshToken(refresh)
                .expiresAt(Instant.now().plusSeconds(7 * 24 * 3600))
                .revoked(false)
                .build());

        return new AuthResponse(access, refresh, jwtService.getAccessTtlSeconds());
    }

    public AuthResponse refresh(String refreshToken) {
        var token = tokens.findByRefreshToken(refreshToken).orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        if (token.isRevoked() || token.getExpiresAt().isBefore(Instant.now()))
            throw new IllegalArgumentException("Refresh token expired or revoked");
        var jws = jwtService.parseRefresh(refreshToken);
        var email = jws.getPayload().getSubject();
        var u = users.findByEmail(email).orElseThrow();

        // rotate
        token.setRevoked(true);
        tokens.save(token);
        return issueTokens(u);
    }

    public void revoke(String refreshToken) {
        tokens.findByRefreshToken(refreshToken).ifPresent(t -> {
            t.setRevoked(true);
            tokens.save(t);
        });
    }


}
