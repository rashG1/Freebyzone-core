package com.freebyzone.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.freebyzone.auth.dto.AuthRequests.Login;
import com.freebyzone.auth.dto.AuthRequests.RefreshToken;
import com.freebyzone.auth.dto.AuthRequests.Register;
import com.freebyzone.auth.dto.AuthRequests.SendCode;
import com.freebyzone.auth.dto.SendCodeResponse;
import com.freebyzone.auth.dto.TokenResponse;
import com.freebyzone.auth.service.AuthService;
import com.freebyzone.auth.service.SessionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;
    private final SessionService sessions;

    public AuthController(AuthService auth, SessionService sessions) {
        this.auth = auth;
        this.sessions = sessions;
    }

    @PostMapping("/register/code")
    @ResponseStatus(HttpStatus.ACCEPTED)
    SendCodeResponse sendCode(@Valid @RequestBody SendCode request) {
        return new SendCodeResponse(auth.sendRegistrationCode(request.phone()).orElse(null));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    TokenResponse register(@Valid @RequestBody Register request) {
        return auth.register(request);
    }

    @PostMapping("/login")
    TokenResponse login(@Valid @RequestBody Login request) {
        return auth.login(request);
    }

    @PostMapping("/refresh")
    TokenResponse refresh(@Valid @RequestBody RefreshToken request) {
        return sessions.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(@Valid @RequestBody RefreshToken request) {

        sessions.end(request.refreshToken());

    }
}
