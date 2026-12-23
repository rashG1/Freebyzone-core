package com.freebyzone.core.offer;

import com.freebyzone.core.admin.AdminLog;
import com.freebyzone.core.common.ApiException;
import com.freebyzone.core.common.ListPage;
import com.freebyzone.core.common.ListSettings;
import com.freebyzone.core.common.PageCache;
import com.freebyzone.core.room.RoomRemoved;
import com.freebyzone.core.shop.Shop;
import com.freebyzone.core.shop.ShopRemoved;
import com.freebyzone.core.shop.ShopService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OfferService {

    private static final UUID NEW_OFFER = new UUID(0, 0);

    private final OfferRepository offers;
    private final OfferQueries queries;
    private final OfferPlaces places;
    private final OfferRules rules;
    private final OfferSettings settings;
    private final ShopService shops;
    private final AdminLog adminLog;
    private final ApplicationEventPublisher events;
    private final ListSettings lists;

    public OfferService(OfferRepository offers, OfferQueries queries, OfferPlaces places, OfferRules rules,
                        OfferSettings settings, ShopService shops, AdminLog adminLog,
                        ApplicationEventPublisher events, ListSettings lists) {
        this.offers = offers;
        this.queries = queries;
        this.places = places;
        this.rules = rules;
        this.settings = settings;
        this.shops = shops;
        this.adminLog = adminLog;
        this.events = events;
        this.lists = lists;
    }

    @Cacheable(cacheNames = PageCache.OFFERS, key = "#filter + ' ' + #page", condition = "#filter.search() == null",
            sync = true)
    public ListPage<OfferView> list(OfferFilter filter, int page) {
        return queries.list(filter, lists.page(page));
    }

    @Cacheable(cacheNames = PageCache.OFFER, sync = true)
    public OfferView show(UUID offerId) {
        return queries.find(offerId).orElseThrow(OfferService::notFound);
    }

    @Transactional(readOnly = true)
    public List<OfferPlace> places(UUID ownerId) {
        return places.all(shops.approvedShopOf(ownerId).getId());
    }

    public ListPage<MyOffer> mine(UUID ownerId, int page) {
        return queries.mine(ownerId, lists.page(page));
    }

    public MyOffer mine(UUID ownerId, UUID offerId) {
        return queries.mine(ownerId, offerId).orElseThrow(OfferService::notFound);
    }

    @Transactional
    public MyOffer create(UUID ownerId, NewOffer request) {
        Shop shop = shops.lockApprovedShopOf(ownerId);
        OfferDetails details = request.offer();
        OfferPlace place = request.roomId() == null ? places.common(shop.getId())
                : places.room(shop.getId(), request.roomId()).orElseThrow(OfferService::roomNotOpen);
        Instant now = Instant.now();
        rules.checkOpening(details, now);
        rules.check(details, place);
        if (place.isFull()) {
            throw ApiException.conflict("The %s plan allows %d live offers here. Wait until one closes, or remove one."
                    .formatted(place.plan().name(), place.plan().liveOffers()));
        }
        freePin(place.roomId(), details.pin(), NEW_OFFER);
        Offer offer = offers.saveAndFlush(new Offer(shop.getId(), place.roomId(), details, now));
        return mine(ownerId, offer.getId());
    }

    @Transactional
    public MyOffer change(UUID ownerId, UUID offerId, OfferDetails details) {
        Shop shop = shops.lockApprovedShopOf(ownerId);
        Offer offer = lockOfferOf(shop, offerId);
        OfferPlace place = offer.getRoomId() == null ? places.common(shop.getId())
                : places.room(shop.getId(), offer.getRoomId()).orElseGet(() -> places.common(shop.getId()));
        Instant now = Instant.now();
        rules.check(details, place);
        freePin(offer.getRoomId(), details.pin(), offerId);
        if (offer.opensAfter(now.plus(settings.lockBeforeOpening()))) {
            rules.checkOpening(details, now);
            offer.replace(details, now);
            offers.flush();
        } else {
            int added = offer.extend(details, now);
            offers.flush();
            offers.addItems(offerId, added);
        }
        events.publishEvent(new OfferChanged(offerId));
        return mine(ownerId, offerId);
    }

    @Transactional
    public void remove(UUID ownerId, UUID offerId) {
        remove(lockOfferOf(shops.lockApprovedShopOf(ownerId), offerId));
    }

    @Transactional
    public void removeByAdmin(UUID adminId, UUID offerId) {
        Offer offer = offers.lock(offerId).orElseThrow(OfferService::notFound);
        adminLog.save(adminId, "OFFER_DELETE", offerId, offer.getTitle());
        remove(offer);
    }

    @EventListener
    @Transactional
    public void on(RoomRemoved room) {
        offers.moveToCommonDashboard(room.roomId());
    }

    @EventListener
    @Transactional
    public void on(ShopRemoved shop) {
        offers.removeAllOf(shop.shopId(), Instant.now());
    }

    private void remove(Offer offer) {
        offer.remove(Instant.now());
        events.publishEvent(new OfferRemoved(offer.getId()));
        events.publishEvent(new OfferChanged(offer.getId()));
    }

    private void freePin(UUID roomId, Integer pin, UUID newOwner) {
        if (roomId != null && pin != null) {
            offers.freePin(roomId, pin, newOwner);
        }
    }

    private Offer lockOfferOf(Shop shop, UUID offerId) {
        return offers.lock(offerId)
                .filter(offer -> offer.getShopId().equals(shop.getId()))
                .orElseThrow(OfferService::notFound);
    }

    private static ApiException roomNotOpen() {
        return ApiException.conflict("This room isn't open, so it can't publish offers.");
    }

    private static ApiException notFound() {
        return ApiException.notFound("This offer was not found.");
    }
}
