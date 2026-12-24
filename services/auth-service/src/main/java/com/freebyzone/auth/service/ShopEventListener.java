package com.freebyzone.auth.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import com.freebyzone.auth.config.MessagingConfig;
import com.freebyzone.auth.dto.ShopEvent;

@Component
public class ShopEventListener {

    private static final Logger log = LoggerFactory.getLogger(ShopEventListener.class);

    private final UserService users;

    public ShopEventListener(UserService users) {
        this.users = users;
    }

    @RabbitListener(queues = MessagingConfig.SHOPS)
    public void on(ShopEvent shop, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String type) {
        switch (type) {
            case "shop.approved" -> users.makeShopOwner(shop.ownerId());
            case "shop.removed" -> users.endShopOwner(shop.ownerId());
            default -> log.debug("Nothing to do for {}", type);
        }
    }
}
