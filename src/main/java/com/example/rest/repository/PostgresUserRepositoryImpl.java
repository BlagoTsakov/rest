package com.example.rest.repository;

import com.example.rest.entity.User;
import com.example.rest.exception.UserAlreadyExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PostgresUserRepositoryImpl implements UserRepository {
    private final UserJpaRepository userJpaRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void addUser(User user) {
        if (userJpaRepository.existsById(user.getUsername())) {
            throw new UserAlreadyExistsException(user.getUsername());
        }

        try {
            // persist (not save/merge) guarantees an INSERT, so a concurrent
            // registration hits the primary key constraint instead of upserting
            entityManager.persist(user);
            entityManager.flush();
        } catch (PersistenceException | DataIntegrityViolationException e) {
            throw new UserAlreadyExistsException(user.getUsername());
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userJpaRepository.findById(username);
    }
}
