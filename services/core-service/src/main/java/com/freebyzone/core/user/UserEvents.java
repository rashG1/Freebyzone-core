package com.freebyzone.core.user;

import com.freebyzone.core.claim.ClaimStore;
import com.freebyzone.core.event.EventQueues;
import com.freebyzone.core.shop.ShopService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UserEvents {

    private static final Logger log = LoggerFactory.getLogger(UserEvents.class);

    private final ShopService shops;
    private final ClaimStore claims;

    public UserEvents(ShopService shops, ClaimStore claims) {
        this.shops = shops;
        this.claims = claims;
    }

    @RabbitListener(queues = EventQueues.USERS)
    @Transactional
    public void on(UserDeleted user) {
        shops.deleteShopOf(user.userId());
        claims.cancelAllOfUser(user.userId());
        log.info("Shop and claims closed for deleted user {}", user.userId());
    }
}
