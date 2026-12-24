package com.freebyzone.gateway.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.RSAEncrypter;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

public final class TestTokens {

    private static final KeyPair SIGNING = newKeys();
    private static final KeyPair ENCRYPTION = newKeys();

    private TestTokens() {
    }

    public static String signingPublicKey() {
        return save("PUBLIC KEY", SIGNING.getPublic().getEncoded());
    }

    public static String encryptionPrivateKey() {
        return save("PRIVATE KEY", ENCRYPTION.getPrivate().getEncoded());
    }

    public static String signed(Duration lasts) {
        return sign(SIGNING, lasts);
    }

    public static String signedByStranger() {
        return sign(newKeys(), Duration.ofMinutes(10));
    }

    public static String encrypt(String signed) {
        try {
            JWEObject encrypted = new JWEObject(
                    new JWEHeader.Builder(JWEAlgorithm.RSA_OAEP_256, EncryptionMethod.A256GCM).contentType("JWT").build(),
                    new Payload(signed));
            encrypted.encrypt(new RSAEncrypter((RSAPublicKey) ENCRYPTION.getPublic()));
            return encrypted.serialize();
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String sign(KeyPair keys, Duration lasts) {
        SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), new JWTClaimsSet.Builder()
                .subject("6f1e0f0e-7f8a-4c56-9f0c-0d5f8a3a1b11")
                .issuer("freebyzone-auth")
                .audience("freebyzone-api")
                .claim("roles", List.of("CUSTOMER"))
                .expirationTime(Date.from(Instant.now().plus(lasts)))
                .build());
        try {
            token.sign(new RSASSASigner(keys.getPrivate()));
            return token.serialize();
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String save(String type, byte[] key) {
        try {
            Path file = Files.createTempFile("test-key", ".pem");
            file.toFile().deleteOnExit();
            Files.writeString(file, "-----BEGIN " + type + "-----\n" + Base64.getMimeEncoder().encodeToString(key)
                    + "\n-----END " + type + "-----\n");
            return file.toUri().toString();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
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
