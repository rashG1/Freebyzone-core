package com.freebyzone.core.event;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.events")
public record EventSettings(@NotBlank String exchange, @Min(1) int batchSize, @NotNull Duration confirmTimeout) {
}
