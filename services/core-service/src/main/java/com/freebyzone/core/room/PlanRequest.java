package com.freebyzone.core.room;

import jakarta.validation.constraints.NotBlank;

public record PlanRequest(@NotBlank String plan) {
}
