package com.freebyzone.core.offer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record NewOffer(UUID roomId, @NotNull @Valid OfferDetails offer) {
}
