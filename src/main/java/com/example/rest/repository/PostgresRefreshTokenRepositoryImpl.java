package com.example.rest.repository;

import com.example.rest.entity.RefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
@ConditionalOnProperty(name = "app.refresh-token-store", havingValue = "postgres")
@RequiredArgsConstructor
public class PostgresRefreshTokenRepositoryImpl implements RefreshTokenRepository {
    private final RefreshTokenJpaRepository refreshTokenJpaRepository;

    @Override
    @Transactional
    public void save(RefreshToken refreshToken) {
        refreshTokenJpaRepository.save(refreshToken);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenJpaRepository.findById(token);
    }

    @Override
    @Transactional
    public void revokeFamily(String familyId) {
        refreshTokenJpaRepository.revokeFamily(familyId);
    }

    @Override
    @Transactional
    public void revokeAllForUser(String username) {
        refreshTokenJpaRepository.revokeAllForUser(username);
    }

    @Override
    @Transactional
    public void deleteExpired() {
        refreshTokenJpaRepository.deleteExpiredBefore(Instant.now());
    }
}
