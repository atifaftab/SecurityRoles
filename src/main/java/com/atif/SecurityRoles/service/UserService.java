package com.atif.SecurityRoles.service;

import com.atif.SecurityRoles.entity.Role;
import com.atif.SecurityRoles.entity.User;
import com.atif.SecurityRoles.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;

    public User me(String email) {
        return users.findByEmail(email).orElseThrow();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void grantAdmin(String email) {
        var u = users.findByEmail(email).orElseThrow();
        u.getRoles().add(new Role(null, "ROLE_ADMIN"));
        users.save(u);
    }
}