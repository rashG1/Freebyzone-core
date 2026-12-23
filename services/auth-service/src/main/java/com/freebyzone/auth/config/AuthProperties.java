package com.freebyzone.auth.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

@ConfigurationProperties(prefix = "freebyzone.auth")
public record AuthProperties(
        String issuer,
        String audience,
        Duration accessTokenTtl,
        Duration sessionTtl,
        Resource signingPrivateKey,
        Resource encryptionPublicKey
) {}
