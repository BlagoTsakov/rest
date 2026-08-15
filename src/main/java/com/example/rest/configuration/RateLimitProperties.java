package com.example.rest.configuration;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "ratelimit.login")
public record RateLimitProperties(
        @Min(1)
        int maxAttempts,

        @NotNull
        Duration duration
) {}
