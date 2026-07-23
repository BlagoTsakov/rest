package com.example.rest.service;

import com.example.rest.entity.RefreshToken;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(String username);

    RefreshToken rotateRefreshToken(String token);

    void revokeRefreshToken(String token);

    void revokeAllRefreshTokens(String username);
}
