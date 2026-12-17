package com.duru.railway.dto;

import com.duru.railway.model.Role;
import com.duru.railway.model.User;

public record UserResponse(Long id, String firstName, String lastName, String email, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole());
    }
}
