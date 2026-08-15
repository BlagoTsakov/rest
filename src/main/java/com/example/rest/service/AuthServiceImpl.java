package com.example.rest.service;

import com.example.rest.entity.RefreshToken;
import com.example.rest.entity.User;
import com.example.rest.exception.InvalidCredentialsException;
import com.example.rest.exception.TooManyLoginAttemptsException;
import com.example.rest.model.TokenResponseDTO;
import com.example.rest.model.UserDTO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserService userService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final RateLimitService rateLimitService;
    private final PasswordEncoder passwordEncoder;

    private final String dummyHash;

    public AuthServiceImpl(UserService userService,
                           JwtService jwtService,
                           RefreshTokenService refreshTokenService,
                           RateLimitService rateLimitService,
                           PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.rateLimitService = rateLimitService;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode("dummy-timing-equalizer");
    }

    @Override
    public TokenResponseDTO register(UserDTO userDTO) {
        userService.addUser(userDTO);
        return issueTokens(userDTO.username());
    }

    @Override
    public TokenResponseDTO login(UserDTO userDTO) {
        String username = userDTO.username();

        if (rateLimitService.isBlocked(username)) {
            throw new TooManyLoginAttemptsException();
        }

        Optional<User> user = userService.findByUsername(username);

        String storedHash = user.map(User::getPassword).orElse(dummyHash);
        boolean matches = passwordEncoder.matches(userDTO.password(), storedHash);

        if (user.isEmpty() || !matches) {
            rateLimitService.recordFailure(username);
            throw new InvalidCredentialsException();
        }

        rateLimitService.reset(username);
        return issueTokens(user.get().getUsername());
    }

    @Override
    public TokenResponseDTO refresh(String refreshToken) {
        RefreshToken rotated = refreshTokenService.rotateRefreshToken(refreshToken);
        String accessToken = jwtService.generateAccessToken(rotated.getUsername());
        return new TokenResponseDTO(accessToken, rotated.getToken());
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revokeRefreshToken(refreshToken);
    }

    @Override
    public void logoutAll(String username) {
        refreshTokenService.revokeAllRefreshTokens(username);
    }

    private TokenResponseDTO issueTokens(String username) {
        String accessToken = jwtService.generateAccessToken(username);
        String refreshToken = refreshTokenService.createRefreshToken(username).getToken();
        return new TokenResponseDTO(accessToken, refreshToken);
    }
}
