package com.freebyzone.core.support;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public final class TestTokens {

    private static final KeyPair KEYS = newKeys();

    private TestTokens() {
    }

    public static String of(UUID userId, String... roles) {
        return create(userId, "freebyzone-auth", "freebyzone-api", Duration.ofMinutes(10), KEYS.getPrivate(), roles);
    }

    public static String wrongIssuer(UUID userId) {
        return create(userId, "someone-else", "freebyzone-api", Duration.ofMinutes(10), KEYS.getPrivate(), "ADMIN");
    }

    public static String wrongAudience(UUID userId) {
        return create(userId, "freebyzone-auth", "other-api", Duration.ofMinutes(10), KEYS.getPrivate(), "ADMIN");
    }

    public static String expired(UUID userId) {
        return create(userId, "freebyzone-auth", "freebyzone-api", Duration.ofMinutes(-5), KEYS.getPrivate(), "ADMIN");
    }

    public static String signedByStranger(UUID userId) {
        return create(userId, "freebyzone-auth", "freebyzone-api", Duration.ofMinutes(10),
                newKeys().getPrivate(), "ADMIN");
    }

    static String publicKeyLocation() {
        try {
            Path file = Files.createTempFile("signing-public", ".pem");
            file.toFile().deleteOnExit();
            String key = Base64.getMimeEncoder().encodeToString(KEYS.getPublic().getEncoded());
            Files.writeString(file, "-----BEGIN PUBLIC KEY-----\n" + key + "\n-----END PUBLIC KEY-----\n");
            return file.toUri().toString();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static String create(UUID userId, String issuer, String audience, Duration lasts,
                                 PrivateKey key, String... roles) {
        Instant now = Instant.now();
        SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), new JWTClaimsSet.Builder()
                .subject(userId.toString())
                .issuer(issuer)
                .audience(audience)
                .claim("roles", List.of(roles))
                .issueTime(Date.from(now.minusSeconds(600)))
                .expirationTime(Date.from(now.plus(lasts)))
                .build());
        try {
            token.sign(new RSASSASigner(key));
            return token.serialize();
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static KeyPair newKeys() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
