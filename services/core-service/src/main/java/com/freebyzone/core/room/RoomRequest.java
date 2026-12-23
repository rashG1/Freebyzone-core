package com.freebyzone.core.room;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RoomRequest(@NotBlank String plan, @NotNull @Valid RoomDetails room) {
}
