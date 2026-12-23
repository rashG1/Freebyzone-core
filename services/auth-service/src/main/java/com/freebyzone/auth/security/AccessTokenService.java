package com.freebyzone.auth.security;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.stereotype.Service;

import com.freebyzone.auth.config.AuthProperties;
import com.freebyzone.auth.entity.User;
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

@Service
public class AccessTokenService {

    private final AuthProperties properties;
    private final RSASSASigner signer;
    private final RSAEncrypter encrypter;

    public AccessTokenService(AuthProperties properties) throws IOException {
        this.properties = properties;
        try (InputStream privateKey = properties.signingPrivateKey().getInputStream();
             InputStream publicKey = properties.encryptionPublicKey().getInputStream()) {
            RSAPrivateKey signingKey = RsaKeyConverters.pkcs8().convert(privateKey);
            RSAPublicKey encryptionKey = RsaKeyConverters.x509().convert(publicKey);
            this.signer = new RSASSASigner(signingKey);
            this.encrypter = new RSAEncrypter(encryptionKey);
        }
    }

    public String create(User user) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .jwtID(UUID.randomUUID().toString())
                .issuer(properties.issuer())
                .audience(properties.audience())
                .subject(user.getId().toString())
                .claim("roles", user.getRoles().stream().map(Enum::name).toList())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plus(properties.accessTokenTtl())))
                .build();
        try {
            SignedJWT signed = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
            signed.sign(signer);

            JWEObject encrypted = new JWEObject(
                    new JWEHeader.Builder(JWEAlgorithm.RSA_OAEP_256, EncryptionMethod.A256GCM)
                            .contentType("JWT")
                            .build(),
                    new Payload(signed));
            encrypted.encrypt(encrypter);
            return encrypted.serialize();
        } catch (JOSEException ex) {
            throw new IllegalStateException("Could not create the access token", ex);
        }
    }
}
