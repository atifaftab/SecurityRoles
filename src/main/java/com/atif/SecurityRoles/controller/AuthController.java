package com.atif.SecurityRoles.controller;


import com.atif.SecurityRoles.dto.request.AuthRequest;
import com.atif.SecurityRoles.dto.request.RegisterRequest;
import com.atif.SecurityRoles.dto.response.AuthResponse;
import com.atif.SecurityRoles.entity.User;
import com.atif.SecurityRoles.service.AuthService;
import com.atif.SecurityRoles.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final RateLimiterService rateLimiter;


    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthResponse> registerAdmin(
            @Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        throttle(http);
        return ResponseEntity.ok(authService.registerWithRole(request, "ROLE_ADMIN"));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterRequest req, HttpServletRequest http) {
        throttle(http);
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid AuthRequest req, HttpServletRequest http) {
        throttle(http);
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestParam String refreshToken, HttpServletRequest http) {
        throttle(http);
        return ResponseEntity.ok(authService.refresh(refreshToken));
    }

    @PostMapping("/revoke")
    public ResponseEntity<Void> revoke(@RequestParam String refreshToken) {
        authService.revoke(refreshToken);
        return ResponseEntity.noContent().build();
    }

    private void throttle(HttpServletRequest http) {
        String ip = http.getRemoteAddr();
        if (!rateLimiter.tryConsume("auth:" + ip)) {
            throw new RuntimeException("Too many requests");
        }
    }
}