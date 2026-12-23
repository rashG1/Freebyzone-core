package com.freebyzone.core.room;

import com.freebyzone.core.admin.AdminLog;
import com.freebyzone.core.admin.DecisionRequest;
import com.freebyzone.core.common.ApiException;
import com.freebyzone.core.common.ListPage;
import com.freebyzone.core.common.ListSettings;
import com.freebyzone.core.common.PageCache;
import com.freebyzone.core.image.ImageStore;
import com.freebyzone.core.plan.PlanSettings;
import com.freebyzone.core.shop.PublicShop;
import com.freebyzone.core.shop.Shop;
import com.freebyzone.core.shop.ShopRemoved;
import com.freebyzone.core.shop.ShopService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomService {

    private static final UUID NEW_ROOM = new UUID(0, 0);

    private final RoomRepository rooms;
    private final ShopService shops;
    private final ImageStore images;
    private final PlanSettings plans;
    private final RoomSettings settings;
    private final AdminLog adminLog;
    private final ApplicationEventPublisher events;
    private final ListSettings lists;

    public RoomService(RoomRepository rooms, ShopService shops, ImageStore images, PlanSettings plans,
                       RoomSettings settings, AdminLog adminLog, ApplicationEventPublisher events, ListSettings lists) {
        this.rooms = rooms;
        this.shops = shops;
        this.images = images;
        this.plans = plans;
        this.settings = settings;
        this.adminLog = adminLog;
        this.events = events;
        this.lists = lists;
    }

    @Transactional
    public RoomView request(UUID ownerId, RoomRequest request) {
        Shop shop = shops.lockApprovedShopOf(ownerId);
        plans.roomPlan(request.plan());
        checkLink(request.room().link(), NEW_ROOM);
        if (rooms.countByShopIdAndStatusNot(shop.getId(), RoomStatus.DELETED) >= settings.perShop()) {
            throw ApiException.conflict("You can have at most %d rooms.".formatted(settings.perShop()));
        }
        return view(rooms.saveAndFlush(new Room(shop.getId(), request.plan(), request.room())), shop);
    }

    @Transactional(readOnly = true)
    public List<RoomView> mine(UUID ownerId) {
        Shop shop = shops.approvedShopOf(ownerId);
        return rooms.findByShopIdAndStatusNotOrderByCreatedAt(shop.getId(), RoomStatus.DELETED).stream()
                .map(room -> view(room, shop))
                .toList();
    }

    @Transactional
    public RoomView change(UUID ownerId, UUID roomId, RoomDetails details) {
        Shop shop = shops.approvedShopOf(ownerId);
        Room room = roomOf(shop, roomId);
        checkLink(details.link(), roomId);
        room.change(details);
        return view(room, shop);
    }

    @Transactional
    public RoomView askForPlan(UUID ownerId, UUID roomId, String plan) {
        Shop shop = shops.approvedShopOf(ownerId);
        Room room = roomOf(shop, roomId);
        plans.roomPlan(plan);
        room.askFor(plan);
        return view(room, shop);
    }

    @Transactional
    public void delete(UUID ownerId, UUID roomId) {
        remove(roomOf(shops.approvedShopOf(ownerId), roomId));
    }

    @Transactional(readOnly = true)
    public void checkOwner(UUID ownerId, UUID roomId) {
        roomOf(shops.approvedShopOf(ownerId), roomId);
    }

    @Transactional
    public RoomView addImage(UUID ownerId, UUID roomId, byte[] content) {
        Shop shop = shops.lockApprovedShopOf(ownerId);
        Room room = roomOf(shop, roomId);
        int limit = imageLimit(room);
        if (images.ofRoom(roomId).size() >= limit) {
            throw ApiException.conflict("Your plan allows %d pictures in this room.".formatted(limit));
        }
        UUID imageId = images.save(roomId, content);
        if (room.getBannerId() == null) {
            room.useBanner(imageId);
        }
        return view(room, shop);
    }

    @Transactional
    public RoomView useBanner(UUID ownerId, UUID roomId, UUID imageId) {
        Shop shop = shops.approvedShopOf(ownerId);
        Room room = roomOf(shop, roomId);
        if (!images.ofRoom(roomId).contains(imageId)) {
            throw ApiException.notFound("This picture is not in your room.");
        }
        room.useBanner(imageId);
        return view(room, shop);
    }

    @Transactional
    public RoomView deleteImage(UUID ownerId, UUID roomId, UUID imageId) {
        Shop shop = shops.lockApprovedShopOf(ownerId);
        Room room = roomOf(shop, roomId);
        if (imageId.equals(room.getBannerId())) {
            room.useBanner(null);
            rooms.flush();
        }
        images.delete(roomId, imageId);
        return view(room, shop);
    }

    @Transactional(readOnly = true)
    public Optional<Room> openRoom(UUID shopId, UUID roomId) {
        return rooms.findByIdAndShopIdAndStatusNot(roomId, shopId, RoomStatus.DELETED)
                .filter(room -> room.isOpen(Instant.now()));
    }

    @Transactional(readOnly = true)
    public List<Room> openRooms(UUID shopId) {
        Instant now = Instant.now();
        return rooms.findByShopIdAndStatusNotOrderByCreatedAt(shopId, RoomStatus.DELETED).stream()
                .filter(room -> room.isOpen(now))
                .toList();
    }

    @Cacheable(cacheNames = PageCache.ROOMS, sync = true)
    @Transactional(readOnly = true)
    public ListPage<RoomCard> open(int page) {
        List<String> featured = plans.featuredCodes();
        return ListPage.of(rooms.findOpen(featured, Instant.now(), lists.page(page)), found -> {
            Room room = found.room();
            return new RoomCard(room.getLink(), room.getName(), room.getAbout(), room.getColor(), room.getBannerId(),
                    found.shop().getName(), found.shop().getPlace(), featured.contains(room.getPlan()));
        });
    }

    @Cacheable(cacheNames = PageCache.ROOM, sync = true)
    @Transactional(readOnly = true)
    public RoomPage show(String link) {
        RoomOfShop found = rooms.findOpen(link, Instant.now()).orElseThrow(RoomService::notFound);
        Room room = found.room();
        return new RoomPage(room.getId(), room.getLink(), room.getName(), room.getAbout(), room.getColor(),
                room.getBannerId(), images.ofRoom(room.getId()), plans.ofRoom(room.getPlan()).featured(),
                PublicShop.from(found.shop()));
    }

    @Transactional(readOnly = true)
    public ListPage<RoomView> waiting(int page) {
        return ListPage.of(rooms.findWaiting(lists.page(page)), found -> view(found.room(), found.shop()));
    }

    @Transactional(readOnly = true)
    public ListPage<RoomView> list(RoomStatus status, int page) {
        return ListPage.of(rooms.findByStatus(status, lists.page(page)), found -> view(found.room(), found.shop()));
    }

    @Transactional
    public RoomView decide(UUID adminId, UUID roomId, DecisionRequest request) {
        String note = request.checkedNote();
        RoomOfShop found = rooms.findWithShop(roomId).orElseThrow(RoomService::notFound);
        Room room = found.room();
        switch (request.decision()) {
            case APPROVE -> room.approve(Duration.ofDays(plans.ofRoom(room.getRequestedPlan()).roomDays()));
            case REFUSE -> room.refuse(note);
            case SUSPEND -> room.suspend(note);
            case RESTORE -> room.restore();
        }
        adminLog.save(adminId, "ROOM_" + request.decision(), roomId, note);
        return view(room, found.shop());
    }

    @Transactional
    public void deleteByAdmin(UUID adminId, UUID roomId) {
        Room room = rooms.findWithShop(roomId).orElseThrow(RoomService::notFound).room();
        adminLog.save(adminId, "ROOM_DELETE", roomId, room.getName());
        remove(room);
    }

    @EventListener
    @Transactional
    public void on(ShopRemoved shop) {
        rooms.findByShopIdAndStatusNotOrderByCreatedAt(shop.shopId(), RoomStatus.DELETED).forEach(this::remove);
    }

    private void remove(Room room) {
        room.delete();
        rooms.flush();
        images.deleteAllOf(room.getId());
        events.publishEvent(new RoomRemoved(room.getId()));
    }

    private void checkLink(String link, UUID roomId) {
        if (settings.reservedLinks().contains(link)
                || rooms.existsByLinkAndStatusNotAndIdNot(link, RoomStatus.DELETED, roomId)) {
            throw ApiException.conflict("This link is taken. Choose another one.");
        }
    }

    private Room roomOf(Shop shop, UUID roomId) {
        return rooms.findByIdAndShopIdAndStatusNot(roomId, shop.getId(), RoomStatus.DELETED)
                .orElseThrow(RoomService::notFound);
    }

    private RoomView view(Room room, Shop shop) {
        return RoomView.from(room, shop, images.ofRoom(room.getId()), imageLimit(room));
    }

    private int imageLimit(Room room) {
        return plans.ofRoom(room.planForLimits()).roomImages();
    }

    private static ApiException notFound() {
        return ApiException.notFound("This room was not found.");
    }
}
