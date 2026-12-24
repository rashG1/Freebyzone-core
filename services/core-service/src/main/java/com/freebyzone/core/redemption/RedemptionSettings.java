package com.freebyzone.core.redemption;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.ZoneId;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.redemptions")
public record RedemptionSettings(@Min(1) int perMinute, @Min(1) @Max(90) int reportDays, @NotNull ZoneId timeZone) {
}
