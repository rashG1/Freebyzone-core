package com.freebyzone.core.shop;

import java.time.Instant;
import java.util.UUID;

public record ShopView(
        UUID id,
        UUID ownerId,
        String name,
        String about,
        String place,
        String phone,
        ShopStatus status,
        String reviewNote,
        Instant createdAt
) {

    public static ShopView from(Shop shop) {
        return new ShopView(shop.getId(), shop.getOwnerId(), shop.getName(), shop.getAbout(), shop.getPlace(),
                shop.getPhone(), shop.getStatus(), shop.getReviewNote(), shop.getCreatedAt());
    }
}
