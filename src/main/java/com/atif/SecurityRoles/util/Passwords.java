package com.atif.SecurityRoles.util;

import org.springframework.security.crypto.password.PasswordEncoder;

public class Passwords {
    public static void ensureStrong(String raw) {
        if (raw == null || raw.length() < 8) throw new IllegalArgumentException("Password too short");
        // add more checks for uppercase/lowercase/digits/symbols as needed
    }

    public static String hash(PasswordEncoder encoder, String raw) { ensureStrong(raw); return encoder.encode(raw); }
}