package com.example.rest.repository;

import com.example.rest.entity.User;

import java.util.Optional;

public interface UserRepository {
    void addUser(User user);

    Optional<User> findByUsername(String username);
}
