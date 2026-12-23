package com.freebyzone.core.offer;

import com.freebyzone.core.image.ImageStore;
import com.freebyzone.core.plan.PlanSettings;
import com.freebyzone.core.room.Room;
import com.freebyzone.core.room.RoomService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
public class OfferPlaces {

    private static final String COMMON_DASHBOARD = "Common dashboard";

    private final RoomService rooms;
    private final ImageStore images;
    private final PlanSettings plans;
    private final OfferQueries offers;

    public OfferPlaces(RoomService rooms, ImageStore images, PlanSettings plans, OfferQueries offers) {
        this.rooms = rooms;
        this.images = images;
        this.plans = plans;
        this.offers = offers;
    }

    public OfferPlace common(UUID shopId) {
        return new OfferPlace(null, COMMON_DASHBOARD, plans.free(), List.of(), offers.countLive(shopId, null));
    }

    public Optional<OfferPlace> room(UUID shopId, UUID roomId) {
        return rooms.openRoom(shopId, roomId).map(this::place);
    }

    public List<OfferPlace> all(UUID shopId) {
        return Stream.concat(Stream.of(common(shopId)), rooms.openRooms(shopId).stream().map(this::place)).toList();
    }

    private OfferPlace place(Room room) {
        return new OfferPlace(room.getId(), room.getName(), plans.ofRoom(room.getPlan()),
                images.ofRoom(room.getId()), offers.countLive(room.getShopId(), room.getId()));
    }
}
