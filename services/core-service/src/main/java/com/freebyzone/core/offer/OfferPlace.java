package com.freebyzone.core.offer;

import com.freebyzone.core.plan.Plan;
import java.util.List;
import java.util.UUID;

public record OfferPlace(UUID roomId, String name, Plan plan, List<UUID> images, int liveOffers) {

    public boolean isFull() {
        return liveOffers >= plan.liveOffers();
    }
}
