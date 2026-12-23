package com.freebyzone.auth.dto;

import java.util.List;

import org.springframework.data.domain.Slice;

import com.freebyzone.auth.entity.User;

public record AdminUserPage(List<AdminUser> items, boolean more) {

    public static AdminUserPage from(Slice<User> users) {
        return new AdminUserPage(users.map(AdminUser::from).getContent(), users.hasNext());
    }
}
