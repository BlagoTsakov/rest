package com.example.rest.service;

import com.example.rest.entity.User;
import com.example.rest.model.UserDTO;
import com.example.rest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.example.rest.mapper.UserMapper.toUser;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void addUser(UserDTO userDTO) {
        userRepository.addUser(toUser(passwordEncoder, userDTO));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
