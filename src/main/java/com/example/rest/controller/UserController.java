package com.example.rest.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.rest.util.Constants.REST_VERSION;

@Slf4j
@RequiredArgsConstructor
@RestController
public class UserController {
    private static final String ME_PATH = "/" + REST_VERSION + "/users/me";

    @GetMapping(ME_PATH)
    public ResponseEntity<String> me(Authentication authentication) {
        return ResponseEntity.ok(authentication.getName());
    }
}
