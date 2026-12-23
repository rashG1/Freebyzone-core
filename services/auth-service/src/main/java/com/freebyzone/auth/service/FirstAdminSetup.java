package com.freebyzone.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.freebyzone.auth.entity.Role;
import com.freebyzone.auth.entity.User;
import com.freebyzone.auth.repository.UserRepository;

@Component
public class FirstAdminSetup implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FirstAdminSetup.class);

    private final UserRepository users;
    private final String phone;

    public FirstAdminSetup(UserRepository users, @Value("${freebyzone.auth.first-admin-phone}") String phone) {
        this.users = users;
        this.phone = phone;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (phone.isBlank()) {
            return;
        }
        if (users.existsByRolesContaining(Role.ADMIN)) {
            log.warn("FIRST_ADMIN_PHONE was ignored because an admin already exists. Remove this setting.");
            return;
        }
        User user = users.findByPhone(phone).filter(User::isActive).orElse(null);
        if (user == null) {
            log.warn("FIRST_ADMIN_PHONE has no active account. Join on the website first, then start again.");
            return;
        }
        user.addRole(Role.ADMIN);
        log.warn("User {} is now the first admin. Remove FIRST_ADMIN_PHONE.", user.getId());
    }
}
