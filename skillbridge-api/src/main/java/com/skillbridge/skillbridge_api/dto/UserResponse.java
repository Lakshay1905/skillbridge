package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.User;

public record UserResponse(Long id, String name, String email, String bio, String city) {

    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getBio(), u.getCity());
    }
}
