package com.freebyzone.core.room;

import com.freebyzone.core.shop.Shop;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RoomView(
        UUID id,
        String link,
        String name,
        String about,
        RoomColor color,
        UUID bannerId,
        List<UUID> images,
        int imageLimit,
        String plan,
        String requestedPlan,
        Instant planEndsAt,
        boolean open,
        RoomStatus status,
        String reviewNote,
        Instant createdAt,
        UUID shopId,
        String shopName
) {

    public static RoomView from(Room room, Shop shop, List<UUID> images, int imageLimit) {
        return new RoomView(room.getId(), room.getLink(), room.getName(), room.getAbout(), room.getColor(),
                room.getBannerId(), images, imageLimit, room.getPlan(), room.getRequestedPlan(),
                room.getPlanEndsAt(), room.isOpen(Instant.now()), room.getStatus(), room.getReviewNote(),
                room.getCreatedAt(), shop.getId(), shop.getName());
    }
}
