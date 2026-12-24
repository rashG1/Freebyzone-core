package com.freebyzone.auth.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.text.ParseException;
import java.util.Base64;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jwt.EncryptedJWT;

public final class TestKeys {

    private static final KeyPair SIGNING = newKeys();
    private static final KeyPair ENCRYPTION = newKeys();

    private TestKeys() {
    }

    static String signingPrivateKey() {
        return save("PRIVATE KEY", SIGNING.getPrivate().getEncoded());
    }

    static String encryptionPublicKey() {
        return save("PUBLIC KEY", ENCRYPTION.getPublic().getEncoded());
    }

    public static String openAsGateway(String accessToken) {
        try {
            EncryptedJWT token = EncryptedJWT.parse(accessToken);
            token.decrypt(new RSADecrypter((RSAPrivateKey) ENCRYPTION.getPrivate()));
            return token.getPayload().toSignedJWT().serialize();
        } catch (ParseException | JOSEException ex) {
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
