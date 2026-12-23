package com.freebyzone.core.claim;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.claims")
public record ClaimSettings(
        @Min(1) int directSlots,
        @Min(1) int jobWorkers,
        @Min(1) int orderedQueues,
        @Min(1) int waitingJobs,
        @Min(1) int jobTries,
        @NotNull Duration confirmTimeout,
        @NotNull Duration offerMemory,
        @NotNull Duration waitingMemory,
        @NotNull Duration soldOutMemory,
        @Min(1) int perMinute
) {

    public int connections() {
        return directSlots + jobWorkers + orderedQueues;
    }
}
