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
import com.freebyzone.auth.entity.UserStatus;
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
    public void makeShopOwner(UUID userId) {
        users.findById(userId).filter(User::isActive).ifPresent(user -> {
            user.addRole(Role.SHOP_OWNER);
            log.info("User {} is now a shop owner", userId);
        });
    }

    @Transactional
    public void endShopOwner(UUID userId) {
        users.findById(userId).ifPresent(user -> {
            user.removeRole(Role.SHOP_OWNER);
            log.info("User {} is no longer a shop owner", userId);
        });
    }

    private User activeUser(UUID userId) {
        User user = users.findById(userId)
                .filter(found -> found.getStatus() != UserStatus.DELETED)
                .orElseThrow(() -> new AuthException(HttpStatus.UNAUTHORIZED, "Please log in again."));
        if (!user.isActive()) {
            throw new AuthException(HttpStatus.FORBIDDEN, "This account is suspended.");
        }
        return user;
    }
}
