package com.example.rest.repository;

import com.example.rest.entity.User;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryUserRepositoryImpl implements UserRepository {
    protected final Map<String, User> users = new ConcurrentHashMap<>();

    @Override
    public User addUser(User user) {
        User previous = users.putIfAbsent(user.getUsername(), user);

        if (previous != null) {
            throw new IllegalStateException("User already exists: " + user.getUsername());
        }

        return user;
    }
}
