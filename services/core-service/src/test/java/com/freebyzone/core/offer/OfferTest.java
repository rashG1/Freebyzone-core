package com.freebyzone.core.offer;

import static org.assertj.core.api.Assertions.assertThat;

import com.freebyzone.core.support.IntegrationTest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class OfferTest extends IntegrationTest {

    @Test
    void anyoneCanSeeAPublishedOffer() {
        UUID shopId = approvedShop(owner);
        Map<String, Object> offer = publish(owner, null, offerDetails("INSTANT", 20));

        asGuest(HttpMethod.GET, "/api/offers/" + offer.get("id")).expectStatus().isOk().expectBody()
                .jsonPath("$.state").isEqualTo("LIVE")
                .jsonPath("$.remaining").isEqualTo(20)
                .jsonPath("$.shopName").isEqualTo("Lake Road Cafe")
                .jsonPath("$.roomLink").isEqualTo(null);
        asGuest(HttpMethod.GET, "/api/offers?shopId=" + shopId).expectStatus().isOk().expectBody()
                .jsonPath("$.items.length()").isEqualTo(1)
                .jsonPath("$.more").isEqualTo(false);
    }

    @Test
    void offersCanBeSearchedByKindAndWords() {
        UUID shopId = approvedShop(owner);
        publish(owner, null, with(offerDetails("INSTANT", 5), "title", "Chocolate cake 100%"));
        publish(owner, null, with(offerDetails("OPEN", null), "title", "Cheap tea"));
        String list = "/api/offers?shopId=" + shopId;

        assertThat(titles(list + "&search=CHOCOLATE")).containsExactly("Chocolate cake 100%");
        assertThat(titles(list + "&search=100%")).containsExactly("Chocolate cake 100%");
        assertThat(titles(list + "&kind=OPEN")).containsExactly("Cheap tea");
        assertThat(titles(list + "&search=nothing")).isEmpty();
        asGuest(HttpMethod.GET, list + "&kind=FAKE").expectStatus().isBadRequest();
    }

    @Test
    void theFreePlanLimitsLiveOffersEvenForRequestsAtTheSameTime() throws Exception {
        approvedShop(owner);
        try (ExecutorService together = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Integer>> answers = IntStream.range(0, 6)
                    .mapToObj(i -> together.submit(() -> post(owner, "/api/offers",
                            newOffer(null, offerDetails("INSTANT", 5))).returnResult(byte[].class).getStatus().value()))
                    .toList();
            List<Integer> statuses = answers.stream().map(OfferTest::get).toList();
            assertThat(statuses).filteredOn(status -> status == 201).hasSize(2);
            assertThat(statuses).filteredOn(status -> status == 409).hasSize(4);
        }
    }

    @Test
    void removingAnOfferMakesRoomForAnother() {
        approvedShop(owner);
        Map<String, Object> first = publish(owner, null, offerDetails("INSTANT", 5));
        publish(owner, null, offerDetails("INSTANT", 5));

        delete(owner, "/api/offers/" + first.get("id")).expectStatus().isNoContent();

        asGuest(HttpMethod.GET, "/api/offers/" + first.get("id")).expectStatus().isNotFound();
        publish(owner, null, offerDetails("INSTANT", 5));
    }

    @Test
    void thePlanLimitsItemsDaysAndPlaces() {
        approvedShop(owner);
        Map<String, Object> details = offerDetails("INSTANT", 100);
        Instant now = Instant.now();

        refused(owner, null, with(details, "stock", 101), "The Free plan allows 100 items in one offer.");
        refused(owner, null, with(with(details, "closesAt", now.plus(8, ChronoUnit.DAYS)), "useUntil",
                now.plus(9, ChronoUnit.DAYS)), "The Free plan allows an offer to stay open for 7 days.");
        refused(owner, null, with(details, "pin", 1), "The Free plan has 0 places at the top of a room.");

        Object roomId = openRoom(owner, "room").get("id");
        publish(owner, roomId, with(details, "stock", 5000));
        refused(owner, roomId, with(details, "stock", 5001), "The Own room plan allows 5,000 items in one offer.");
        refused(owner, roomId, with(details, "pin", 4), "The Own room plan has 3 places at the top of a room.");
    }

    @Test
    void wrongDetailsAreRefused() {
        approvedShop(owner);
        Map<String, Object> details = offerDetails("INSTANT", 5);
        Instant now = Instant.now();

        refused(owner, null, with(details, "stock", null), "Enter how many items you give.");
        refused(owner, null, with(details, "opensAt", now.minus(1, ChronoUnit.HOURS)),
                "Choose an opening time from now on.");
        refused(owner, null, with(details, "closesAt", now.plus(1, ChronoUnit.MINUTES)),
                "Keep the offer open for at least 10 minutes.");
        refused(owner, null, with(details, "useUntil", now.plus(5, ChronoUnit.MINUTES)),
                "People must be able to use the offer until it closes.");
        refused(owner, null, offerDetails("OPEN", 5), "An open offer has no item limit. Leave the number empty.");
        refused(owner, null, with(offerDetails("DRAW", 5), "resultsAt", null),
                "A draw needs a results time, and other offers don't have one.");
        refused(owner, null, with(offerDetails("DRAW", 5), "useUntil", now.plus(3, ChronoUnit.HOURS)),
                "Winners need at least 24 hours after the results to confirm and use their prize.");
        refused(owner, null, with(offerDetails("OPEN", null), "keepOrder", true),
                "Only claim now offers can keep the order.");
        post(owner, "/api/offers", newOffer(null, with(details, "title", " "))).expectStatus().isBadRequest();
    }

    @Test
    void aLiveOfferCanGetMoreButNeverLess() {
        approvedShop(owner);
        Map<String, Object> details = offerDetails("INSTANT", 20);
        Map<String, Object> offer = publish(owner, null, details);
        String path = "/api/offers/" + offer.get("id");
        jdbc.sql("UPDATE offers SET remaining = 3 WHERE id = ?").param(UUID.fromString((String) offer.get("id"))).update();

        assertThat(offerOf(read(put(owner, path, with(details, "stock", 25)))))
                .containsEntry("stock", 25).containsEntry("remaining", 8);
        put(owner, path, with(details, "stock", 24)).expectStatus().isEqualTo(409);
        put(owner, path, with(with(details, "stock", 25), "title", "Free tea")).expectStatus().isEqualTo(409);
        put(owner, path, with(with(details, "stock", 25), "kind", "OPEN")).expectStatus().is4xxClientError();
        put(owner, path, with(with(details, "stock", 25), "closesAt", Instant.now().plus(30, ChronoUnit.MINUTES)))
                .expectStatus().isEqualTo(409);
        read(put(owner, path, with(with(details, "stock", 25), "category", "FOOD")));
    }

    @Test
    void anOfferCanBeChangedFreelyBeforeItOpens() {
        approvedShop(owner);
        Map<String, Object> later = later(offerDetails("OPEN", null));
        String path = "/api/offers/" + publish(owner, null, later).get("id");

        Map<String, Object> changed = with(with(with(later, "kind", "INSTANT"), "stock", 30), "title", "Free tea");
        assertThat(offerOf(read(put(owner, path, changed)))).containsEntry("state", "UPCOMING")
                .containsEntry("kind", "INSTANT").containsEntry("remaining", 30).containsEntry("title", "Free tea");
        assertThat(offerOf(read(put(owner, path, with(changed, "stock", 10))))).containsEntry("remaining", 10);
    }

    @Test
    void roomOffersHavePlacesAndPictures() {
        approvedShop(owner);
        Map<String, Object> room = openRoom(owner, "room");
        String images = "/api/rooms/" + room.get("id") + "/images";
        Object imageId = ((List<?>) read(upload(owner, images, picture(40, 30))).get("images")).getFirst();
        Map<String, Object> details = offerDetails("INSTANT", 5);
        publish(owner, room.get("id"), with(with(details, "title", "First"), "pin", 1));
        publish(owner, room.get("id"), with(details, "title", "Normal"));
        publish(owner, room.get("id"), with(with(with(details, "title", "Second"), "pin", 2), "imageId", imageId));
        String list = "/api/offers?roomId=" + room.get("id");
        assertThat(titles(list)).containsExactly("First", "Second", "Normal");

        publish(owner, room.get("id"), with(with(details, "title", "New first"), "pin", 1));
        assertThat(titles(list)).startsWith("New first", "Second");

        refused(owner, null, with(details, "imageId", imageId), "Choose a picture from this room.");
        refused(owner, room.get("id"), with(details, "imageId", UUID.randomUUID()), "Choose a picture from this room.");
    }

    @Test
    void offersMoveToTheCommonDashboardWhenTheirRoomIsDeleted() {
        approvedShop(owner);
        Map<String, Object> room = openRoom(owner, "room");
        Object offerId = publish(owner, room.get("id"), with(offerDetails("INSTANT", 5), "pin", 1)).get("id");

        delete(owner, "/api/rooms/" + room.get("id")).expectStatus().isNoContent();

        asGuest(HttpMethod.GET, "/api/offers/" + offerId).expectStatus().isOk().expectBody()
                .jsonPath("$.roomLink").isEqualTo(null)
                .jsonPath("$.pinned").isEqualTo(false);
        post(owner, "/api/offers", newOffer(room.get("id"), offerDetails("INSTANT", 5))).expectStatus().isEqualTo(409);
    }

    @Test
    void thePlacesToPublishShowWhatIsLeft() {
        approvedShop(owner);
        openRoom(owner, "premium");
        publish(owner, null, offerDetails("INSTANT", 5));

        get(owner, "/api/offers/places").expectStatus().isOk().expectBody()
                .jsonPath("$[0].name").isEqualTo("Common dashboard")
                .jsonPath("$[0].liveOffers").isEqualTo(1)
                .jsonPath("$[0].plan.liveOffers").isEqualTo(2)
                .jsonPath("$[1].name").isEqualTo("Lake Road Lounge")
                .jsonPath("$[1].plan.name").isEqualTo("Premium")
                .jsonPath("$[1].full").isEqualTo(false);
    }

    @Test
    void anotherShopCannotTouchMyOffer() {
        approvedShop(owner);
        approvedShop(customer);
        Object roomId = openRoom(owner, "room").get("id");
        String path = "/api/offers/" + publish(owner, roomId, offerDetails("INSTANT", 5)).get("id");

        put(customer, path, offerDetails("INSTANT", 50)).expectStatus().isNotFound();
        delete(customer, path).expectStatus().isNotFound();
        get(customer, path.replace("offers/", "offers/mine/")).expectStatus().isNotFound();
        post(customer, "/api/offers", newOffer(roomId, offerDetails("INSTANT", 5))).expectStatus().isEqualTo(409);
        asGuest(HttpMethod.DELETE, path).expectStatus().isUnauthorized();
        asGuest(HttpMethod.GET, "/api/offers/mine").expectStatus().isUnauthorized();
    }

    @Test
    void anAdminCanRemoveOffersAndASuspendedShopIsHidden() {
        UUID shopId = approvedShop(owner);
        Object first = publish(owner, null, offerDetails("INSTANT", 5)).get("id");
        Object second = publish(owner, null, offerDetails("INSTANT", 5)).get("id");

        delete(owner, "/api/admin/offers/" + first).expectStatus().isForbidden();
        delete(admin, "/api/admin/offers/" + first).expectStatus().isNoContent();
        asGuest(HttpMethod.GET, "/api/offers/" + first).expectStatus().isNotFound();

        read(post(admin, "/api/admin/shops/" + shopId + "/decision", Map.of("decision", "SUSPEND", "note", "Spam.")));
        asGuest(HttpMethod.GET, "/api/offers/" + second).expectStatus().isNotFound();
        post(owner, "/api/offers", newOffer(null, offerDetails("INSTANT", 5))).expectStatus().isForbidden();
    }

    private static Map<String, Object> later(Map<String, Object> details) {
        Instant opens = Instant.now().plus(1, ChronoUnit.DAYS);
        return with(with(with(details, "opensAt", opens), "closesAt", opens.plus(1, ChronoUnit.HOURS)),
                "useUntil", opens.plus(2, ChronoUnit.HOURS));
    }

    private void refused(UUID shopOwner, Object roomId, Map<String, Object> details, String reason) {
        post(shopOwner, "/api/offers", newOffer(roomId, details)).expectStatus().isBadRequest().expectBody()
                .jsonPath("$.detail").isEqualTo(reason);
    }

    @SuppressWarnings("unchecked")
    private List<String> titles(String path) {
        List<Map<String, Object>> items = (List<Map<String, Object>>) read(asGuest(HttpMethod.GET, path)).get("items");
        return items.stream().map(offer -> (String) offer.get("title")).toList();
    }

    private static Integer get(Future<Integer> answer) {
        try {
            return answer.get();
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
