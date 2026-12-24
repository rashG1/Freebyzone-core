package com.freebyzone.core.room;

import com.freebyzone.core.shop.PublicShop;
import java.util.List;
import java.util.UUID;

public record RoomPage(
        UUID id,
        String link,
        String name,
        String about,
        RoomColor color,
        UUID bannerId,
        List<UUID> images,
        boolean featured,
        PublicShop shop
) {
}
