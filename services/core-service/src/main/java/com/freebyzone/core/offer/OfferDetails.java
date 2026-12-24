package com.freebyzone.core.offer;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public record OfferDetails(
        @NotNull OfferKind kind,
        Boolean keepOrder,
        @NotNull OfferCategory category,
        @NotBlank @Size(min = 3, max = 60) String title,
        @NotBlank @Size(min = 3, max = 160) String about,
        @NotBlank @Size(min = 3, max = 300) String conditions,
        @Min(1) Integer stock,
        @NotNull Instant opensAt,
        @NotNull Instant closesAt,
        Instant resultsAt,
        @NotNull Instant useUntil,
        UUID imageId,
        @Min(1) Integer pin
) {

    public OfferDetails {
        keepOrder = Boolean.TRUE.equals(keepOrder);
        title = title == null ? null : title.strip();
        about = about == null ? null : about.strip();
        conditions = conditions == null ? null : conditions.strip();
    }

    public ClaimMode mode() {
        if (kind == OfferKind.DRAW) {
            return ClaimMode.DRAW;
        }
        return keepOrder ? ClaimMode.QUEUED : ClaimMode.DIRECT;
    }
}
