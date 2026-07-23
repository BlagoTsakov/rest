package com.example.rest.service;

import com.example.rest.entity.User;
import com.example.rest.model.UserDTO;

public interface UserService {
    User addUser(UserDTO userDTO);
}
