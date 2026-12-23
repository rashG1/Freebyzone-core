package com.freebyzone.core.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.freebyzone.core.support.IntegrationTest;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;

class EventTest extends IntegrationTest {

    private static final String EXCHANGE = "freebyzone.events";

    @Autowired
    private AmqpAdmin broker;

    @Autowired
    private RabbitTemplate rabbit;

    @Test
    void otherServicesHearAboutShops() {
        Queue listener = new Queue("test." + UUID.randomUUID());
        broker.declareQueue(listener);
        broker.declareBinding(new Binding(listener.getName(), Binding.DestinationType.QUEUE, EXCHANGE, "shop.*", null));

        UUID shopId = approvedShop(owner);
        delete(admin, "/api/admin/shops/" + shopId).expectStatus().isNoContent();

        for (String type : new String[] {"shop.approved", "shop.removed"}) {
            Message message = nextAbout(shopId, listener);
            assertThat(message.getMessageProperties().getReceivedRoutingKey()).isEqualTo(type);
            assertThat(message.getMessageProperties().getMessageId()).isNotBlank();
            assertThat(new String(message.getBody())).contains(owner.toString());
        }
        broker.deleteQueue(listener.getName());
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(jdbc.sql("SELECT count(*) FROM outbox WHERE body LIKE ?").param("%" + shopId + "%")
                        .query(Integer.class).single()).isZero());
    }

    @Test
    void aDeletedUserLosesTheShopAndTheClaims() {
        approvedShop(owner);
        Map<String, Object> mine = publish(owner, null, offerDetails("INSTANT", 5));
        UUID otherOwner = UUID.randomUUID();
        approvedShop(otherOwner);
        Map<String, Object> other = publish(otherOwner, null, offerDetails("INSTANT", 5));
        claim(owner, other);
        claim(customer, mine);

        rabbit.convertAndSend(EXCHANGE, "user.deleted", Map.of("userId", owner));

        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            get(owner, "/api/shops/mine").expectStatus().isNotFound();
            assertThat(claimIn(answer(owner, other))).containsEntry("status", "CANCELLED");
            assertThat(claimIn(answer(customer, mine))).containsEntry("status", "CANCELLED");
        });
    }

    private Message nextAbout(UUID shopId, Queue listener) {
        Message message;
        do {
            message = rabbit.receive(listener.getName(), 10_000);
            assertThat(message).isNotNull();
        } while (!new String(message.getBody()).contains(shopId.toString()));
        return message;
    }
}
