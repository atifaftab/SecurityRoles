package com.atif.SecurityRoles.dto;

import java.time.Instant;
import java.util.List;

public record ApiError(String path, int status, String error, String message, Instant timestamp, List<String> details) {
}
