package com.freebyzone.core.room;

import java.util.UUID;

public record RoomCard(
        String link,
        String name,
        String about,
        RoomColor color,
        UUID bannerId,
        String shopName,
        String place,
        boolean featured
) {
}
