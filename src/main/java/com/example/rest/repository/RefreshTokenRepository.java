package com.example.rest.repository;

import com.example.rest.entity.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository {
    void save(RefreshToken refreshToken);

    Optional<RefreshToken> findByToken(String token);

    void revokeFamily(String familyId);

    void revokeAllForUser(String username);

    void deleteExpired();
}
