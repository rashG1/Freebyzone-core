package com.freebyzone.core.plan;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record Plan(
        @NotBlank String name,
        boolean ownRoom,
        @Min(0) int roomDays,
        @Min(1) int liveOffers,
        @Min(1) int itemsPerOffer,
        @Min(1) int daysPerOffer,
        @Min(0) int roomImages,
        @Min(0) int pinnedOffers,
        boolean featured
) {

    @AssertTrue(message = "a plan with its own room needs room-days")
    boolean isRoomTimeSet() {
        return !ownRoom || roomDays > 0;
    }
}
