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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.rest.util.Constants.REST_VERSION;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/" + REST_VERSION + "/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<TokenResponseDTO> register(@Valid @RequestBody UserDTO userDTO) {
        log.debug("register: {}", userDTO.username());
        TokenResponseDTO tokenResponse = authService.register(userDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(tokenResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody UserDTO userDTO) {
        log.debug("login: {}", userDTO.username());
        return ResponseEntity.ok(authService.login(userDTO));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refresh(@Valid @RequestBody RefreshRequestDTO refreshRequestDTO) {
        log.debug("refresh token request");
        return ResponseEntity.ok(authService.refresh(refreshRequestDTO.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequestDTO refreshRequestDTO) {
        log.debug("logout request");
        authService.logout(refreshRequestDTO.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(Authentication authentication) {
        log.debug("logout-all: {}", authentication.getName());
        authService.logoutAll(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
