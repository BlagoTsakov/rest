package com.example.rest.service;

import com.example.rest.model.TokenResponseDTO;
import com.example.rest.model.UserDTO;

public interface AuthService {
    TokenResponseDTO register(UserDTO userDTO);

    TokenResponseDTO login(UserDTO userDTO);

    TokenResponseDTO refresh(String refreshToken);

    void logout(String refreshToken);

    void logoutAll(String username);
}
