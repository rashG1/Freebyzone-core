package com.freebyzone.core.room;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record BannerRequest(@NotNull UUID imageId) {
}
