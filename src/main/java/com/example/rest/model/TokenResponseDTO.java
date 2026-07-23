package com.example.rest.model;

public record TokenResponseDTO(
        String accessToken,
        String refreshToken
) {}
