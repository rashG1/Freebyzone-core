package com.freebyzone.auth.controller;

import java.util.UUID;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.freebyzone.auth.dto.AuthRequests.AddShopOwner;
import com.freebyzone.auth.dto.UserResponse;
import com.freebyzone.auth.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/me")
    UserResponse me(@AuthenticationPrincipal Jwt token) {
        return users.me(userId(token));
    }

    @PostMapping("/admin/shop-owners")
    UserResponse addShopOwner(@AuthenticationPrincipal Jwt token, @Valid @RequestBody AddShopOwner request) {
        return users.addShopOwner(userId(token), request.phone());
    }

    @DeleteMapping("/admin/shop-owners/{userId}")
    UserResponse removeShopOwner(@AuthenticationPrincipal Jwt token, @PathVariable UUID userId) {
        return users.removeShopOwner(userId(token), userId);
    }

    private static UUID userId(Jwt token) {
        return UUID.fromString(token.getSubject());
    }
}
