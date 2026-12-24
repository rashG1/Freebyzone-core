package com.freebyzone.core.draw;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.draws")
public record DrawSettings(@NotNull Duration waitForLastEntries, @Min(0) int standbyPerPrize) {
}
