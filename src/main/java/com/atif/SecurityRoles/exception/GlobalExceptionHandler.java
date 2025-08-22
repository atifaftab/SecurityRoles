package com.atif.SecurityRoles.exception;

import com.atif.SecurityRoles.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCreds(BadCredentialsException ex, HttpServletRequest req) {
        return build(req, HttpStatus.UNAUTHORIZED, "Bad credentials", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var details = ex.getBindingResult().getFieldErrors().stream().map(fe -> fe.getField() + ": " + fe.getDefaultMessage()).collect(Collectors.toList());
        return build(req, HttpStatus.BAD_REQUEST, "Validation failed", "Invalid request");
//                .mapBody(err -> new ApiError(err.path(), err.status(), err.error(), err.message(), err.timestamp(), details));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegal(IllegalArgumentException ex, HttpServletRequest req) {
        return build(req, HttpStatus.BAD_REQUEST, "Invalid operation", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAny(Exception ex, HttpServletRequest req) {
        return build(req, HttpStatus.INTERNAL_SERVER_ERROR, "Server error", ex.getMessage());
    }

    private ResponseEntity<ApiError> build(HttpServletRequest req, HttpStatus status, String error, String message) {
        var err = new ApiError(req.getRequestURI(), status.value(), error, message, Instant.now(), java.util.List.of());
        return ResponseEntity.status(status).body(err);
    }
}