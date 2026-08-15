package com.example.rest.service;

import com.example.rest.configuration.RateLimitProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisRateLimitServiceImpl implements RateLimitService {
    private static final String KEY_PREFIX = "ratelimit:login:";

    private final StringRedisTemplate redisTemplate;
    private final RateLimitProperties properties;

    @Override
    public boolean isBlocked(String key) {
        String count = redisTemplate.opsForValue().get(KEY_PREFIX + key);
        return count != null && Integer.parseInt(count) >= properties.maxAttempts();
    }

    @Override
    public void recordFailure(String key) {
        String redisKey = KEY_PREFIX + key;
        Long count = redisTemplate.opsForValue().increment(redisKey);

        if (count != null && count == 1) {
            redisTemplate.expire(redisKey, properties.duration());
        }
    }

    @Override
    public void reset(String key) {
        redisTemplate.delete(KEY_PREFIX + key);
    }
}
