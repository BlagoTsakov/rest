package com.example.rest.model;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequestDTO(
        @NotBlank
        String refreshToken
) {
    @Override
    public String toString() {
        return "RefreshRequestDTO[refreshToken=***]";
    }
}
