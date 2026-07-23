package com.example.rest.mapper;

import com.example.rest.entity.User;
import com.example.rest.model.UserDTO;
import org.springframework.security.crypto.password.PasswordEncoder;

public final class UserMapper {
    private UserMapper() {}

    public static User toUser(PasswordEncoder passwordEncoder, UserDTO userDTO) {
        return new User(userDTO.getUsername(), passwordEncoder.encode(userDTO.getPassword()));
    }
}
