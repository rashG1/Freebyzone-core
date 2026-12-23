package com.freebyzone.core.event;

import com.freebyzone.core.shop.ShopApproved;
import com.freebyzone.core.shop.ShopRemoved;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ShopEvents {

    private final Outbox outbox;

    public ShopEvents(Outbox outbox) {
        this.outbox = outbox;
    }

    @EventListener
    public void on(ShopApproved event) {
        outbox.add("shop.approved", event);
    }

    @EventListener
    public void on(ShopRemoved event) {
        outbox.add("shop.removed", event);
    }
}
