package com.skillbridge.skillbridge_api.dto;

import com.skillbridge.skillbridge_api.entity.User;

public record UserSummary(Long id, String name, String city) {

    public static UserSummary from(User u) {
        return new UserSummary(u.getId(), u.getName(), u.getCity());
    }
}
