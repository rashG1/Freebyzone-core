package com.freebyzone.auth.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freebyzone.auth.dto.AdminUser;
import com.freebyzone.auth.dto.AdminUserPage;
import com.freebyzone.auth.dto.UserDeleted;
import com.freebyzone.auth.entity.Role;
import com.freebyzone.auth.entity.User;
import com.freebyzone.auth.entity.UserStatus;
import com.freebyzone.auth.exception.AuthException;
import com.freebyzone.auth.repository.AdminLog;
import com.freebyzone.auth.repository.LoginSessionRepository;
import com.freebyzone.auth.repository.Outbox;
import com.freebyzone.auth.repository.UserRepository;

@Service
public class UserAdminService {

    private final UserRepository users;
    private final LoginSessionRepository sessions;
    private final AdminLog log;
    private final Outbox outbox;
    private final int pageSize;

    public UserAdminService(UserRepository users, LoginSessionRepository sessions, AdminLog log, Outbox outbox,
                            @Value("${freebyzone.auth.list-size}") int pageSize) {
        this.users = users;
        this.sessions = sessions;
        this.log = log;
        this.outbox = outbox;
        this.pageSize = pageSize;
    }

    @Transactional(readOnly = true)
    public AdminUserPage list(UUID adminId, String search, int page) {
        requireAdmin(adminId);
        return AdminUserPage.from(users.search(pattern(search), PageRequest.of(page, pageSize)));
    }

    @Transactional
    public AdminUser suspend(UUID adminId, UUID userId) {
        User user = lock(adminId, userId);
        user.suspend();
        sessions.revokeAllOf(userId, Instant.now());
        log.save(adminId, "USER_SUSPENDED", userId);
        return AdminUser.from(user);
    }

    @Transactional
    public AdminUser restore(UUID adminId, UUID userId) {
        User user = lock(adminId, userId);
        user.restore();
        log.save(adminId, "USER_RESTORED", userId);
        return AdminUser.from(user);
    }

    @Transactional
    public void delete(UUID adminId, UUID userId) {
        lock(adminId, userId).delete();
        sessions.revokeAllOf(userId, Instant.now());
        log.save(adminId, "USER_DELETED", userId);
        outbox.add("user.deleted", new UserDeleted(userId));
    }

    private User lock(UUID adminId, UUID userId) {
        requireAdmin(adminId);
        User user = users.lock(userId)
                .filter(found -> found.getStatus() != UserStatus.DELETED)
                .orElseThrow(() -> new AuthException(HttpStatus.NOT_FOUND, "This user was not found."));
        if (user.getRoles().contains(Role.ADMIN)) {
            throw new AuthException(HttpStatus.CONFLICT, "Admin accounts can't be changed here.");
        }
        return user;
    }

    private void requireAdmin(UUID userId) {
        boolean admin = users.findById(userId).filter(User::isActive)
                .filter(user -> user.getRoles().contains(Role.ADMIN)).isPresent();
        if (!admin) {
            throw new AuthException(HttpStatus.FORBIDDEN, "Only an admin can do this.");
        }
    }

    private static String pattern(String search) {
        return "%" + search.strip().toLowerCase().replaceAll("([\\\\%_])", "\\\\$1") + "%";
    }
}
