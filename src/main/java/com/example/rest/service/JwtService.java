package com.example.rest.service;

import java.util.Optional;

public interface JwtService {
    String generateAccessToken(String username);

    Optional<String> validateAndExtractUsername(String token);
}
