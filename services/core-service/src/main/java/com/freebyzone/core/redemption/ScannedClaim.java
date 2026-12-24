package com.freebyzone.core.redemption;

import com.freebyzone.core.claim.ClaimStatus;
import java.time.Instant;
import java.util.UUID;

public record ScannedClaim(
        UUID offerId,
        String title,
        String conditions,
        ClaimStatus status,
        Instant claimedAt,
        Instant useUntil,
        Instant redeemedAt
) {
}
