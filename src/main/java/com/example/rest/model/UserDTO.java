package com.example.rest.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserDTO(
        @NotBlank
        @Size(min = 3, max = 50)
        @Pattern(regexp = "^[\\w.-]+$", message = "may only contain letters, digits, '.', '-' and '_'")
        String username,

        @NotBlank
        @Size(min = 5, max = 25)
        String password
) {
    @Override
    public String toString() {
        return "UserDTO[username=" + username + ", password=***]";
    }
}
