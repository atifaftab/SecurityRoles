package com.atif.SecurityRoles.repository;

import com.atif.SecurityRoles.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByRefreshToken(String token);
    void deleteByRefreshToken(String token);
}
