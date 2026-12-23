package com.freebyzone.core.claim;

import java.time.Instant;
import java.util.UUID;

public record ClaimJob(UUID offerId, UUID userId, Instant requestedAt) {
}
