package com.freebyzone.core.offer;

import jakarta.validation.constraints.Size;
import java.util.UUID;

public record OfferFilter(OfferKind kind, @Size(max = 60) String search, UUID shopId, UUID roomId) {

    public OfferFilter {
        search = search == null || search.isBlank() ? null : search.strip();
    }
}
