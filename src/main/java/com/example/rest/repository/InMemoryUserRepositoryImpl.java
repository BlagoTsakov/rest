package com.example.rest.repository;

import com.example.rest.entity.User;
import com.example.rest.exception.UserAlreadyExistsException;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryUserRepositoryImpl implements UserRepository {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    @Override
    public void addUser(User user) {
        User previous = users.putIfAbsent(user.getUsername(), user);

        if (previous != null) {
            throw new UserAlreadyExistsException(user.getUsername());
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }
}
