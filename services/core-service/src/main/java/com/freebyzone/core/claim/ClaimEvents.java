package com.freebyzone.core.claim;

import com.freebyzone.core.offer.OfferChanged;
import com.freebyzone.core.offer.OfferRemoved;
import com.freebyzone.core.shop.ShopRemoved;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ClaimEvents {

    private final ClaimStore store;
    private final ClaimMemory memory;
    private final OpenOffers offers;

    public ClaimEvents(ClaimStore store, ClaimMemory memory, OpenOffers offers) {
        this.store = store;
        this.memory = memory;
        this.offers = offers;
    }

    @EventListener
    @Transactional
    public void on(OfferRemoved offer) {
        store.cancelWaiting(offer.offerId());
    }

    @EventListener
    @Transactional
    public void on(ShopRemoved shop) {
        store.cancelAllOfShop(shop.shopId());
    }

    @TransactionalEventListener
    public void on(OfferChanged offer) {
        offers.forget(offer.offerId());
        memory.clearSoldOut(offer.offerId());
    }
}
