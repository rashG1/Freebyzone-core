package com.freebyzone.core.config;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.pages")
public record PageSettings(@NotNull Duration keepFor) {
}
