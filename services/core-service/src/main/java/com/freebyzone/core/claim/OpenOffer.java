package com.freebyzone.core.claim;

import com.freebyzone.core.offer.ClaimMode;
import com.freebyzone.core.offer.OfferKind;
import java.time.Instant;
import java.util.Optional;

public record OpenOffer(OfferKind kind, ClaimMode mode, Instant opensAt, Instant closesAt) {

    public Optional<Refusal> refusalAt(Instant time) {
        if (opensAt.isAfter(time)) {
            return Optional.of(Refusal.NOT_OPEN);
        }
        return closesAt.isAfter(time) ? Optional.empty() : Optional.of(Refusal.CLOSED);
    }
}
