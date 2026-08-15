package com.example.rest.service;

public interface RateLimitService {
    boolean isBlocked(String key);

    void recordFailure(String key);

    void reset(String key);
}
