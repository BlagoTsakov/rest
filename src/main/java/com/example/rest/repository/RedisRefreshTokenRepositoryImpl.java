package com.example.rest.repository;

import com.example.rest.entity.RefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

@Repository
@ConditionalOnProperty(name = "app.refresh-token-store", havingValue = "redis", matchIfMissing = true)
@RequiredArgsConstructor
public class RedisRefreshTokenRepositoryImpl implements RefreshTokenRepository {
    private static final String TOKEN_KEY = "rt:token:";
    private static final String FAMILY_KEY = "rt:family:";
    private static final String USER_KEY = "rt:user:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void save(RefreshToken refreshToken) {
        Duration ttl = Duration.between(Instant.now(), refreshToken.getExpiresAt());
        if (ttl.isNegative() || ttl.isZero()) {
            return;
        }

        String json = objectMapper.writeValueAsString(refreshToken);
        redisTemplate.opsForValue().set(TOKEN_KEY + refreshToken.getToken(), json, ttl);

        String familyKey = FAMILY_KEY + refreshToken.getFamilyId();
        redisTemplate.opsForSet().add(familyKey, refreshToken.getToken());
        redisTemplate.expire(familyKey, ttl);

        String userKey = USER_KEY + refreshToken.getUsername();
        redisTemplate.opsForSet().add(userKey, refreshToken.getToken());
        redisTemplate.expire(userKey, ttl);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        String json = redisTemplate.opsForValue().get(TOKEN_KEY + token);
        return json == null
                ? Optional.empty()
                : Optional.of(objectMapper.readValue(json, RefreshToken.class));
    }

    @Override
    public void revokeFamily(String familyId) {
        revokeAllIn(FAMILY_KEY + familyId);
    }

    @Override
    public void revokeAllForUser(String username) {
        revokeAllIn(USER_KEY + username);
    }

    @Override
    public void deleteExpired() {
        // Nothing to do: Redis removes expired token keys itself via TTL.
    }

    private void revokeAllIn(String setKey) {
        Set<String> tokens = redisTemplate.opsForSet().members(setKey);
        if (tokens == null) {
            return;
        }

        for (String token : tokens) {
            String tokenKey = TOKEN_KEY + token;
            String json = redisTemplate.opsForValue().get(tokenKey);
            if (json == null) {
                continue; // already expired and removed by Redis
            }

            RefreshToken refreshToken = objectMapper.readValue(json, RefreshToken.class);
            refreshToken.setRevoked(true);

            Long remainingSeconds = redisTemplate.getExpire(tokenKey);
            if (remainingSeconds != null && remainingSeconds > 0) {
                redisTemplate.opsForValue().set(tokenKey,
                        objectMapper.writeValueAsString(refreshToken),
                        Duration.ofSeconds(remainingSeconds));
            }
        }
    }
}
