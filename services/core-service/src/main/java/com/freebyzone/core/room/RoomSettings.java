package com.freebyzone.core.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.rooms")
public record RoomSettings(@Min(1) int perShop, @NotNull Set<String> reservedLinks) {
}
