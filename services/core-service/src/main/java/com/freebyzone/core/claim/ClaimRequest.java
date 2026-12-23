package com.freebyzone.core.claim;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ClaimRequest(@NotNull UUID offerId) {
}
