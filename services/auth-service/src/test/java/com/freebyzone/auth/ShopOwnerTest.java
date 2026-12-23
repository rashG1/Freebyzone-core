package com.freebyzone.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;

import com.freebyzone.auth.support.IntegrationTest;

class ShopOwnerTest extends IntegrationTest {

    @Autowired
    private RabbitTemplate rabbit;

    @Test
    void anApprovedShopMakesItsOwnerAShopOwner() {
        Person kasun = join("Kasun");
        Map<String, Object> shop = Map.of("shopId", UUID.randomUUID(), "ownerId", kasun.id());

        rabbit.convertAndSend("freebyzone.events", "shop.approved", shop);
        waitForRoles(kasun, "CUSTOMER", "SHOP_OWNER");

        rabbit.convertAndSend("freebyzone.events", "shop.approved", shop);
        rabbit.convertAndSend("freebyzone.events", "shop.removed", shop);
        waitForRoles(kasun, "CUSTOMER");
    }

    private void waitForRoles(Person person, String... roles) {
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(read(send(HttpMethod.GET, "/api/auth/me", person, null)))
                        .containsEntry("roles", List.of(roles)));
    }
}
