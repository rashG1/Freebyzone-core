package com.freebyzone.core.shop;

import java.util.UUID;

public record PublicShop(UUID id, String name, String about, String place, String phone) {

    public static PublicShop from(Shop shop) {
        return new PublicShop(shop.getId(), shop.getName(), shop.getAbout(), shop.getPlace(), shop.getPhone());
    }
}
