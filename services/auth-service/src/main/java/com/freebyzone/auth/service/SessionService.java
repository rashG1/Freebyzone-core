package com.freebyzone.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freebyzone.auth.config.AuthProperties;
import com.freebyzone.auth.dto.TokenResponse;
import com.freebyzone.auth.entity.LoginSession;
import com.freebyzone.auth.entity.User;
import com.freebyzone.auth.exception.AuthException;
import com.freebyzone.auth.repository.LoginSessionRepository;
import com.freebyzone.auth.repository.UserRepository;
import com.freebyzone.auth.security.AccessTokenService;

@Service
public class SessionService {

    private final SecureRandom random = new SecureRandom();
    private final LoginSessionRepository sessions;
    private final UserRepository users;
    private final AccessTokenService accessTokens;
    private final AuthProperties properties;

    public SessionService(LoginSessionRepository sessions, UserRepository users,
                          AccessTokenService accessTokens, AuthProperties properties) {
        this.sessions = sessions;
        this.users = users;
        this.accessTokens = accessTokens;
        this.properties = properties;
    }

    @Transactional
    public TokenResponse start(User user) {
        String secret = newSecret();
        LoginSession session = sessions.save(
                new LoginSession(user.getId(), hash(secret), Instant.now().plus(properties.sessionTtl())));
        return respond(user, session.getId(), secret);
    }

    @Transactional(noRollbackFor = AuthException.class)
    public TokenResponse refresh(String refreshToken) {
        ParsedToken token = parse(refreshToken);
        String newSecret = newSecret();
        Instant now = Instant.now();

        if (sessions.rotate(token.sessionId(), hash(token.secret()), hash(newSecret), now) == 0) {
            sessions.revoke(token.sessionId(), now);
            throw invalidToken();
        }

        LoginSession session = sessions.findById(token.sessionId()).orElseThrow(SessionService::invalidToken);
        User user = users.findById(session.getUserId()).orElseThrow(SessionService::invalidToken);
        if (!user.isActive()) {
            sessions.revoke(session.getId(), now);
            throw new AuthException(HttpStatus.FORBIDDEN, "This account is suspended.");
        }
        return respond(user, session.getId(), newSecret);
    }

    @Transactional
    public void end(String refreshToken) {
        ParsedToken token = parse(refreshToken);
        sessions.revokeCurrent(token.sessionId(), hash(token.secret()), Instant.now());
    }

    private TokenResponse respond(User user, UUID sessionId, String secret) {
        return new TokenResponse(
                accessTokens.create(user), sessionId + "." + secret, properties.accessTokenTtl().toSeconds());
    }

    private String newSecret() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static ParsedToken parse(String token) {
        String[] parts = token.split("\\.", 2);
        if (parts.length != 2) {
            throw invalidToken();
        }
        try {
            return new ParsedToken(UUID.fromString(parts[0]), parts[1]);
        } catch (IllegalArgumentException ex) {
            throw invalidToken();
        }
    }

    private static String hash(String secret) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static AuthException invalidToken() {
        return new AuthException(HttpStatus.UNAUTHORIZED, "Please log in again.");
    }

    private record ParsedToken(UUID sessionId, String secret) {
    }
}
