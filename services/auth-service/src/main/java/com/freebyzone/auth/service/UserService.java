package com.freebyzone.auth.service;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freebyzone.auth.dto.UserResponse;
import com.freebyzone.auth.entity.Role;
import com.freebyzone.auth.entity.User;
import com.freebyzone.auth.exception.AuthException;
import com.freebyzone.auth.repository.UserRepository;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Transactional(readOnly = true)
    public UserResponse me(UUID userId) {
        return UserResponse.from(activeUser(userId));
    }

    @Transactional
    public UserResponse addShopOwner(UUID adminId, String phone) {
        requireAdmin(adminId);
        User user = users.findByPhone(phone).orElseThrow(UserService::userNotFound);
        if (!user.isActive()) {
            throw new AuthException(HttpStatus.CONFLICT, "This account is suspended.");
        }
        user.addRole(Role.SHOP_OWNER);
        log.info("Admin {} added SHOP_OWNER to user {}", adminId, user.getId());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse removeShopOwner(UUID adminId, UUID userId) {
        requireAdmin(adminId);
        User user = users.findById(userId).orElseThrow(UserService::userNotFound);
        user.removeRole(Role.SHOP_OWNER);
        log.info("Admin {} removed SHOP_OWNER from user {}", adminId, userId);
        return UserResponse.from(user);
    }

    private void requireAdmin(UUID userId) {
        if (!activeUser(userId).getRoles().contains(Role.ADMIN)) {
            throw new AuthException(HttpStatus.FORBIDDEN, "Only an admin can do this.");
        }
    }

    private User activeUser(UUID userId) {
        User user = users.findById(userId)
                .orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "Please log in again."));
        if (!user.isActive()) {
            throw new AuthException(HttpStatus.FORBIDDEN, "This account is suspended.");
        }
        return user;
    }

    private static AuthException userNotFound() {
        return new AuthException(HttpStatus.NOT_FOUND, "No account was found. Ask them to join first.");
    }
}
