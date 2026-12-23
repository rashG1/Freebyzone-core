package com.freebyzone.core.image;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.images")
public record ImageSettings(
        @Min(200) int longestSide,
        @Min(1) long maxPixels,
        @DecimalMin("0.1") @DecimalMax("1.0") float quality
) {
}
