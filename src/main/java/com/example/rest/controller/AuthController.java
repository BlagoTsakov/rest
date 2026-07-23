package com.example.rest.controller;

import com.example.rest.model.UserDTO;
import com.example.rest.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.example.rest.util.Constants.REST_VERSION;

@Slf4j
@RequiredArgsConstructor
@RestController
public class AuthController {
    private static final String AUTH = "auth";
    private static final String REGISTER = "register";
    private static final String REGISTER_PATH = REST_VERSION + "/" + AUTH + "/" + REGISTER;

    private final UserService userService;

    @PostMapping(REGISTER_PATH)
    public ResponseEntity<String> handlePost(@Validated @RequestBody UserDTO userDTO) {
        String username = userDTO.getUsername();
        log.info("handlePost: {}", username);
        userService.addUser(userDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(username);
    }
}
