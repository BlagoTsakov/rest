package com.example.rest.mapper;

import com.example.rest.entity.User;
import com.example.rest.model.UserDTO;

final public class UserMapper {
    private UserMapper() {}

    public static User toUser(UserDTO userDTO) {
        return new User(userDTO.getUsername(), userDTO.getPassword());
    }
}
