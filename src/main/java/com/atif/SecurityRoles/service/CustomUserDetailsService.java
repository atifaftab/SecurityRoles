package com.atif.SecurityRoles.service;


import com.atif.SecurityRoles.entity.User;
import com.atif.SecurityRoles.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = users.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getPasswordHash())
                .accountLocked(!u.isAccountNonLocked())
                .disabled(!u.isEnabled())
                .authorities(u.getRoles().stream().map(r -> r.getName()).toArray(String[]::new))
                .build();
    }
}