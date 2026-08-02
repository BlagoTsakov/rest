package com.example.rest.controller;

import com.example.rest.model.UserResponseDTO;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.rest.util.Constants.API_BASE;

@RestController
@RequestMapping(API_BASE + "/users")
public class UserController {

    @GetMapping("/me")
    public UserResponseDTO me(Authentication authentication) {
        return new UserResponseDTO(authentication.getName());
    }
}
