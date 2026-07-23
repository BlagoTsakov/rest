package com.example.rest.repository;

import com.example.rest.entity.RefreshToken;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryRefreshTokenRepositoryImpl implements RefreshTokenRepository {
    private final Map<String, RefreshToken> tokens = new ConcurrentHashMap<>();

    @Override
    public void save(RefreshToken refreshToken) {
        tokens.put(refreshToken.getToken(), refreshToken);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return Optional.ofNullable(tokens.get(token));
    }

    @Override
    public void revokeFamily(String familyId) {
        tokens.values().stream()
                .filter(token -> token.getFamilyId().equals(familyId))
                .forEach(token -> token.setRevoked(true));
    }

    @Override
    public void revokeAllForUser(String username) {
        tokens.values().stream()
                .filter(token -> token.getUsername().equals(username))
                .forEach(token -> token.setRevoked(true));
    }

    @Override
    public void deleteExpired() {
        tokens.values().removeIf(RefreshToken::isExpired);
    }
}
