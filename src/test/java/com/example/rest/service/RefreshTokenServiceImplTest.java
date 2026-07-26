package com.example.rest.service;

import com.example.rest.configuration.JwtProperties;
import com.example.rest.entity.RefreshToken;
import com.example.rest.exception.InvalidRefreshTokenException;
import com.example.rest.repository.InMemoryRefreshTokenRepositoryImpl;
import com.example.rest.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefreshTokenServiceImplTest {

    private RefreshTokenRepository repository;
    private RefreshTokenServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryRefreshTokenRepositoryImpl();
        JwtProperties properties = new JwtProperties(
                "0123456789012345678901234567890123456789",
                Duration.ofMinutes(15),
                Duration.ofDays(7));
        service = new RefreshTokenServiceImpl(repository, properties);
    }

    @Test
    void createIssuesUnrevokedTokenWithFamily() {
        RefreshToken token = service.createRefreshToken("blago");

        assertNotNull(token.getToken());
        assertNotNull(token.getFamilyId());
        assertEquals("blago", token.getUsername());
        assertFalse(token.isRevoked());
        assertFalse(token.isExpired());
        assertTrue(repository.findByToken(token.getToken()).isPresent());
    }

    @Test
    void eachCreateStartsNewFamily() {
        RefreshToken first = service.createRefreshToken("blago");
        RefreshToken second = service.createRefreshToken("blago");

        assertNotEquals(first.getFamilyId(), second.getFamilyId());
    }

    @Test
    void rotateRevokesOldAndKeepsFamily() {
        RefreshToken original = service.createRefreshToken("blago");
        RefreshToken rotated = service.rotateRefreshToken(original.getToken());

        assertNotEquals(original.getToken(), rotated.getToken());
        assertEquals(original.getFamilyId(), rotated.getFamilyId());
        assertFalse(rotated.isRevoked());
        assertTrue(repository.findByToken(original.getToken()).orElseThrow().isRevoked());
    }

    @Test
    void rotateUnknownTokenThrows() {
        assertThrows(InvalidRefreshTokenException.class,
                () -> service.rotateRefreshToken("no-such-token"));
    }

    @Test
    void reuseOfRotatedTokenRevokesWholeFamily() {
        RefreshToken original = service.createRefreshToken("blago");
        RefreshToken rotated = service.rotateRefreshToken(original.getToken());

        assertThrows(InvalidRefreshTokenException.class,
                () -> service.rotateRefreshToken(original.getToken()));

        assertTrue(repository.findByToken(rotated.getToken()).orElseThrow().isRevoked());
        assertThrows(InvalidRefreshTokenException.class,
                () -> service.rotateRefreshToken(rotated.getToken()));
    }

    @Test
    void expiredTokenIsRejectedAndFamilyRevoked() {
        RefreshToken token = service.createRefreshToken("blago");
        repository.findByToken(token.getToken()).orElseThrow()
                .setExpiresAt(Instant.now().minusSeconds(1));

        assertThrows(InvalidRefreshTokenException.class,
                () -> service.rotateRefreshToken(token.getToken()));
    }

    @Test
    void revokeRefreshTokenKillsItsFamilyOnly() {
        RefreshToken sessionOne = service.createRefreshToken("blago");
        RefreshToken sessionTwo = service.createRefreshToken("blago");

        service.revokeRefreshToken(sessionOne.getToken());

        assertTrue(repository.findByToken(sessionOne.getToken()).orElseThrow().isRevoked());
        assertFalse(repository.findByToken(sessionTwo.getToken()).orElseThrow().isRevoked());
    }

    @Test
    void revokeRefreshTokenIsIdempotentForUnknownToken() {
        service.revokeRefreshToken("no-such-token");
    }

    @Test
    void revokeAllKillsEverySessionOfUserOnly() {
        RefreshToken blagoOne = service.createRefreshToken("blago");
        RefreshToken blagoTwo = service.createRefreshToken("blago");
        RefreshToken other = service.createRefreshToken("someone-else");

        service.revokeAllRefreshTokens("blago");

        assertTrue(repository.findByToken(blagoOne.getToken()).orElseThrow().isRevoked());
        assertTrue(repository.findByToken(blagoTwo.getToken()).orElseThrow().isRevoked());
        assertFalse(repository.findByToken(other.getToken()).orElseThrow().isRevoked());
    }
}
