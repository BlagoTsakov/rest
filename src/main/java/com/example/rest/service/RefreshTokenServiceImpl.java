package com.example.rest.service;

import com.example.rest.configuration.JwtProperties;
import com.example.rest.entity.RefreshToken;
import com.example.rest.exception.InvalidRefreshTokenException;
import com.example.rest.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public RefreshToken createRefreshToken(String username) {
        return createInFamily(username, UUID.randomUUID().toString());
    }

    @Override
    public RefreshToken rotateRefreshToken(String token) {
        RefreshToken existing = refreshTokenRepository.findByToken(token)
                .orElseThrow(InvalidRefreshTokenException::new);

        if (existing.isRevoked()) {
            log.warn("Refresh token reuse detected for user '{}', revoking family {}",
                    existing.getUsername(), existing.getFamilyId());
            refreshTokenRepository.revokeFamily(existing.getFamilyId());
            throw new InvalidRefreshTokenException();
        }

        if (existing.isExpired()) {
            refreshTokenRepository.revokeFamily(existing.getFamilyId());
            throw new InvalidRefreshTokenException();
        }

        existing.setRevoked(true);
        refreshTokenRepository.save(existing);

        return createInFamily(existing.getUsername(), existing.getFamilyId());
    }

    @Override
    public void revokeRefreshToken(String token) {
        refreshTokenRepository.findByToken(token)
                .ifPresent(existing -> refreshTokenRepository.revokeFamily(existing.getFamilyId()));
    }

    @Override
    public void revokeAllRefreshTokens(String username) {
        refreshTokenRepository.revokeAllForUser(username);
    }

    private RefreshToken createInFamily(String username, String familyId) {
        refreshTokenRepository.deleteExpired();

        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes))
                .username(username)
                .familyId(familyId)
                .expiresAt(Instant.now().plus(jwtProperties.refreshTokenTtl()))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);
        return refreshToken;
    }
}
