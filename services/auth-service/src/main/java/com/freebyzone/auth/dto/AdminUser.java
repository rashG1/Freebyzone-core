package com.freebyzone.auth.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.freebyzone.auth.entity.Role;
import com.freebyzone.auth.entity.User;
import com.freebyzone.auth.entity.UserStatus;

public record AdminUser(UUID id, String name, String phone, List<Role> roles, UserStatus status, Instant joinedAt) {

    public static AdminUser from(User user) {
        return new AdminUser(user.getId(), user.getName(), user.getPhone(),
                user.getRoles().stream().sorted().toList(), user.getStatus(), user.getCreatedAt());
    }
}
