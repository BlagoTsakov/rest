package com.example.rest.entity;

import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String username;

    @ToString.Exclude
    private String password;
}
