package com.freebyzone.core.offer;

import java.time.Instant;
import java.util.UUID;

public record OfferView(
        UUID id,
        OfferKind kind,
        OfferState state,
        OfferCategory category,
        String title,
        String about,
        String conditions,
        Integer stock,
        Integer remaining,
        Instant opensAt,
        Instant closesAt,
        Instant resultsAt,
        Instant useUntil,
        UUID imageId,
        boolean pinned,
        UUID shopId,
        String shopName,
        String shopPlace,
        String roomLink,
        String roomName,
        Integer entries,
        String entryPrint,
        String drawSeed,
        Instant drawnAt
) {
}
