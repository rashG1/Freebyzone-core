package com.freebyzone.core.claim;

import com.freebyzone.core.offer.OfferCategory;
import com.freebyzone.core.offer.OfferKind;
import java.time.Instant;
import java.util.UUID;

public record ClaimView(
        UUID offerId,
        OfferKind kind,
        OfferCategory category,
        String title,
        String conditions,
        UUID imageId,
        UUID shopId,
        String shopName,
        String shopPlace,
        ClaimStatus status,
        String code,
        Integer standbyNumber,
        Instant claimedAt,
        Instant useUntil,
        Instant resultsAt,
        Instant confirmBy,
        Instant redeemedAt
) {
}
