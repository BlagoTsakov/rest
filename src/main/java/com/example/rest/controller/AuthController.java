package com.example.rest.controller;

import com.example.rest.model.RefreshRequestDTO;
import com.example.rest.model.TokenResponseDTO;
import com.example.rest.model.UserDTO;
import com.example.rest.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.example.rest.util.Constants.REST_VERSION;

@Slf4j
@RequiredArgsConstructor
@RestController
public class AuthController {
    private static final String AUTH_PATH = "/" + REST_VERSION + "/auth";
    private static final String REGISTER_PATH = AUTH_PATH + "/register";
    private static final String LOGIN_PATH = AUTH_PATH + "/login";
    private static final String REFRESH_PATH = AUTH_PATH + "/refresh";
    private static final String LOGOUT_PATH = AUTH_PATH + "/logout";
    private static final String LOGOUT_ALL_PATH = AUTH_PATH + "/logout-all";

    private final AuthService authService;

    @PostMapping(REGISTER_PATH)
    public ResponseEntity<TokenResponseDTO> register(@Valid @RequestBody UserDTO userDTO) {
        log.info("register: {}", userDTO.getUsername());
        TokenResponseDTO tokenResponse = authService.register(userDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(tokenResponse);
    }

    @PostMapping(LOGIN_PATH)
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody UserDTO userDTO) {
        log.info("login: {}", userDTO.getUsername());
        return ResponseEntity.ok(authService.login(userDTO));
    }

    @PostMapping(REFRESH_PATH)
    public ResponseEntity<TokenResponseDTO> refresh(@Valid @RequestBody RefreshRequestDTO refreshRequestDTO) {
        log.info("refresh token request");
        return ResponseEntity.ok(authService.refresh(refreshRequestDTO.getRefreshToken()));
    }

    @PostMapping(LOGOUT_PATH)
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequestDTO refreshRequestDTO) {
        log.info("logout request");
        authService.logout(refreshRequestDTO.getRefreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(LOGOUT_ALL_PATH)
    public ResponseEntity<Void> logoutAll(Authentication authentication) {
        log.info("logout-all: {}", authentication.getName());
        authService.logoutAll(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
