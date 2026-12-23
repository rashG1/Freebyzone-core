package com.freebyzone.auth.service;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freebyzone.auth.dto.AuthRequests.Login;
import com.freebyzone.auth.dto.AuthRequests.Register;
import com.freebyzone.auth.dto.TokenResponse;
import com.freebyzone.auth.entity.User;
import com.freebyzone.auth.exception.AuthException;
import com.freebyzone.auth.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository users;
    private final PhoneCodeService phoneCodes;
    private final SessionService sessions;
    private final SmsSender sms;
    private final PasswordEncoder encoder;
    private final String dummyHash;

    public AuthService(UserRepository users, PhoneCodeService phoneCodes, SessionService sessions,
                       SmsSender sms, PasswordEncoder encoder) {
        this.users = users;
        this.phoneCodes = phoneCodes;
        this.sessions = sessions;
        this.sms = sms;
        this.encoder = encoder;
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    public Optional<String> sendRegistrationCode(String phone) {
        String code = phoneCodes.create(phone);
        String message = users.existsByPhone(phone)
                ? "You already have a FreebyZone account. Please log in."
                : "Your FreebyZone code is " + code + ". Do not share it.";
        sms.send(phone, message);
        return sms.messageForScreen(message);
    }

    @Transactional(noRollbackFor = AuthException.class)
    public TokenResponse register(Register request) {
        phoneCodes.check(request.phone(), request.code());
        User user = users.saveAndFlush(
                new User(request.phone(), request.name().strip(), encoder.encode(request.password())));
        return sessions.start(user);
    }

    public TokenResponse login(Login request) {
        User user = users.findByPhone(request.phone()).orElse(null);

        boolean correct = encoder.matches(request.password(), user != null ? user.getPasswordHash() : dummyHash);
        if (user == null || !correct) {
            throw new AuthException(HttpStatus.UNAUTHORIZED, "Phone number or password is wrong.");
        }
        if (!user.isActive()) {
            throw new AuthException(HttpStatus.FORBIDDEN, "This account is suspended.");
        }
        return sessions.start(user);
    }
}
