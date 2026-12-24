package com.freebyzone.gateway.config;

import java.net.URI;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "freebyzone.services")
public record ServiceUrls(URI auth, URI core) {}
