package com.freebyzone.auth.controller;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.freebyzone.auth.dto.AdminUser;
import com.freebyzone.auth.dto.AdminUserPage;
import com.freebyzone.auth.service.UserAdminService;

@RestController
@RequestMapping("/api/auth/admin/users")
public class UserAdminController {

    private final UserAdminService users;

    public UserAdminController(UserAdminService users) {
        this.users = users;
    }

    @GetMapping
    AdminUserPage list(@AuthenticationPrincipal Jwt token,
                       @RequestParam(defaultValue = "") @Size(max = 100) String search,
                       @RequestParam(defaultValue = "0") @Min(0) @Max(10_000) int page) {
        return users.list(id(token), search, page);
    }

    @PostMapping("/{userId}/suspend")
    AdminUser suspend(@AuthenticationPrincipal Jwt token, @PathVariable UUID userId) {
        return users.suspend(id(token), userId);
    }

    @PostMapping("/{userId}/restore")
    AdminUser restore(@AuthenticationPrincipal Jwt token, @PathVariable UUID userId) {
        return users.restore(id(token), userId);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal Jwt token, @PathVariable UUID userId) {
        users.delete(id(token), userId);
    }

    private static UUID id(Jwt token) {
        return UUID.fromString(token.getSubject());
    }
}
