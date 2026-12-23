package com.freebyzone.auth.dto;

import java.util.List;
import java.util.UUID;

import com.freebyzone.auth.entity.Role;
import com.freebyzone.auth.entity.User;

public record UserResponse(UUID id, String name, String phone, List<Role> roles) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getPhone(),
                user.getRoles().stream().sorted().toList());
    }
}
