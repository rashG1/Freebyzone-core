package com.freebyzone.core.offer;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.offers")
public record OfferSettings(
        @NotNull Duration planAhead,
        @NotNull Duration lockBeforeOpening,
        @NotNull Duration shortestOpenTime,
        @NotNull Duration longestUseTime,
        @NotNull Duration resultsAfter,
        @NotNull Duration resultsWithin,
        @NotNull Duration winnerConfirms
) {
}
