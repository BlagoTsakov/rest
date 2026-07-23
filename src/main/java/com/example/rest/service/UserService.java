package com.example.rest.service;

import com.example.rest.entity.User;
import com.example.rest.model.UserDTO;

import java.util.Optional;

public interface UserService {
    void addUser(UserDTO userDTO);

    Optional<User> findByUsername(String username);
}
