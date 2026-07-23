package com.example.rest.service;

import com.example.rest.entity.User;
import com.example.rest.model.UserDTO;
import com.example.rest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static com.example.rest.mapper.UserMapper.toUser;

@Service
@RequiredArgsConstructor
public class InMemoryUserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User addUser(UserDTO userDTO) {
        return userRepository.addUser(toUser(userDTO));
    }
}
