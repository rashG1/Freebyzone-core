package com.freebyzone.core.room;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.freebyzone.core.support.IntegrationTest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

class RoomTest extends IntegrationTest {

    @Test
    void aRoomOpensAfterApprovalForTheDaysOfItsPlan() {
        approvedShop(owner);
        String link = newLink();
        Map<String, Object> room = read(post(owner, "/api/rooms", roomRequest("room", link)));
        assertThat(room).containsEntry("status", "PENDING").containsEntry("open", false)
                .containsEntry("requestedPlan", "room").containsEntry("imageLimit", 5);
        asGuest(HttpMethod.GET, "/api/rooms/" + link).expectStatus().isNotFound();

        Map<String, Object> approved = approve(room);

        assertThat(approved).containsEntry("status", "ACTIVE").containsEntry("open", true).containsEntry("plan", "room");
        assertThat(Instant.parse((String) approved.get("planEndsAt")))
                .isCloseTo(Instant.now().plus(30, ChronoUnit.DAYS), within(1, ChronoUnit.MINUTES));
        asGuest(HttpMethod.GET, "/api/rooms/" + link).expectStatus().isOk().expectBody()
                .jsonPath("$.name").isEqualTo("Lake Road Lounge")
                .jsonPath("$.shop.name").isEqualTo("Lake Road Cafe");
    }

    @Test
    void onlyApprovedShopsCanAskForARoom() {
        post(owner, "/api/rooms", roomRequest("room", newLink())).expectStatus().isForbidden();
        read(post(owner, "/api/shops", shopDetails("Waiting Shop")));
        post(owner, "/api/rooms", roomRequest("room", newLink())).expectStatus().isForbidden();
    }

    @Test
    void theFreePlanAndUnknownPlansHaveNoRoom() {
        approvedShop(owner);
        post(owner, "/api/rooms", roomRequest("free", newLink())).expectStatus().isBadRequest();
        post(owner, "/api/rooms", roomRequest("gold", newLink())).expectStatus().isBadRequest();
    }

    @Test
    void linksAreUniqueAndSomeAreReserved() {
        approvedShop(owner);
        approvedShop(customer);
        String link = newLink();
        read(post(owner, "/api/rooms", roomRequest("room", link)));

        post(customer, "/api/rooms", roomRequest("room", link)).expectStatus().isEqualTo(409);
        post(customer, "/api/rooms", roomRequest("room", "freebyzone")).expectStatus().isEqualTo(409);
        post(customer, "/api/rooms", roomRequest("room", "Big Link!")).expectStatus().isBadRequest();
    }

    @Test
    void aShopHasALimitedNumberOfRooms() {
        approvedShop(owner);
        for (int i = 0; i < 3; i++) {
            read(post(owner, "/api/rooms", roomRequest("room", newLink())));
        }
        post(owner, "/api/rooms", roomRequest("room", newLink())).expectStatus().isEqualTo(409);
    }

    @Test
    void renewingAddsDaysAndAnotherPlanStartsToday() {
        approvedShop(owner);
        Map<String, Object> room = approve(read(post(owner, "/api/rooms", roomRequest("room", newLink()))));
        String plan = "/api/rooms/" + room.get("id") + "/plan";

        read(post(owner, plan, Map.of("plan", "room")));
        post(owner, plan, Map.of("plan", "room")).expectStatus().isEqualTo(409);
        assertThat(Instant.parse((String) approve(room).get("planEndsAt")))
                .isCloseTo(Instant.now().plus(60, ChronoUnit.DAYS), within(1, ChronoUnit.MINUTES));

        read(post(owner, plan, Map.of("plan", "premium")));
        assertThat(Instant.parse((String) approve(room).get("planEndsAt")))
                .isCloseTo(Instant.now().plus(30, ChronoUnit.DAYS), within(1, ChronoUnit.MINUTES));
    }

    @Test
    void aRefusedRequestLeavesAnOpenRoomOpen() {
        approvedShop(owner);
        Map<String, Object> room = approve(read(post(owner, "/api/rooms", roomRequest("room", newLink()))));
        read(post(owner, "/api/rooms/" + room.get("id") + "/plan", Map.of("plan", "premium")));

        assertThat(decide(room, Map.of("decision", "REFUSE", "note", "The payment did not arrive.")))
                .containsEntry("open", true).containsEntry("plan", "room")
                .containsEntry("reviewNote", "The payment did not arrive.");
    }

    @Test
    void aRefusedRoomCanBeFixedAndSentAgain() {
        approvedShop(owner);
        Map<String, Object> room = read(post(owner, "/api/rooms", roomRequest("room", newLink())));
        assertThat(decide(room, Map.of("decision", "REFUSE", "note", "Use your own shop name.")))
                .containsEntry("status", "REFUSED");
        String path = "/api/rooms/" + room.get("id");
        read(put(owner, path, roomDetails(newLink())));

        assertThat(read(post(owner, path + "/plan", Map.of("plan", "room")))).containsEntry("status", "PENDING");
        assertThat(approve(room)).containsEntry("open", true);
    }

    @Test
    void anotherShopCannotTouchMyRoom() {
        approvedShop(owner);
        approvedShop(customer);
        String path = "/api/rooms/" + read(post(owner, "/api/rooms", roomRequest("room", newLink()))).get("id");

        put(customer, path, roomDetails(newLink())).expectStatus().isNotFound();
        delete(customer, path).expectStatus().isNotFound();
        post(customer, path + "/plan", Map.of("plan", "premium")).expectStatus().isNotFound();
        upload(customer, path + "/images", picture(20, 20)).expectStatus().isNotFound();
    }

    @Test
    void theLinkOfAnApprovedRoomStaysTheSame() {
        approvedShop(owner);
        String link = newLink();
        Map<String, Object> room = approve(read(post(owner, "/api/rooms", roomRequest("room", link))));
        String path = "/api/rooms/" + room.get("id");

        put(owner, path, roomDetails(newLink())).expectStatus().isEqualTo(409);
        put(owner, path, roomDetails(link)).expectStatus().isOk();
    }

    @Test
    void aRoomIsHiddenWhenItsPlanEndsOrTheShopIsSuspended() {
        UUID shopId = approvedShop(owner);
        String link = newLink();
        Map<String, Object> room = approve(read(post(owner, "/api/rooms", roomRequest("room", link))));
        String decision = "/api/admin/shops/" + shopId + "/decision";

        read(post(admin, decision, Map.of("decision", "SUSPEND", "note", "Checking complaints.")));
        asGuest(HttpMethod.GET, "/api/rooms/" + link).expectStatus().isNotFound();
        read(post(admin, decision, Map.of("decision", "RESTORE")));
        asGuest(HttpMethod.GET, "/api/rooms/" + link).expectStatus().isOk();

        jdbc.sql("UPDATE rooms SET plan_ends_at = now() - interval '1 minute' WHERE id = ?")
                .param(UUID.fromString((String) room.get("id"))).update();
        asGuest(HttpMethod.GET, "/api/rooms/" + link).expectStatus().isNotFound();
    }

    @Test
    void picturesFollowThePlanLimit() {
        approvedShop(owner);
        Map<String, Object> room = approve(read(post(owner, "/api/rooms", roomRequest("room", newLink()))));
        String images = "/api/rooms/" + room.get("id") + "/images";
        Map<String, Object> latest = null;
        for (int i = 0; i < 5; i++) {
            latest = read(upload(owner, images, picture(40 + i, 30)));
        }
        upload(owner, images, picture(50, 50)).expectStatus().isEqualTo(409);

        List<?> ids = (List<?>) latest.get("images");
        assertThat(ids).hasSize(5);
        assertThat(latest).containsEntry("bannerId", ids.getFirst());
        asGuest(HttpMethod.GET, "/api/images/" + ids.getFirst()).expectStatus().isOk()
                .expectHeader().contentType("image/jpeg")
                .expectHeader().valueEquals("Cache-Control", "max-age=31536000, public, immutable");

        Map<String, Object> moved = read(put(owner, "/api/rooms/" + room.get("id") + "/banner",
                Map.of("imageId", ids.get(1))));
        assertThat(moved).containsEntry("bannerId", ids.get(1));
        assertThat(read(delete(owner, images + "/" + ids.get(1)))).containsEntry("bannerId", null);
    }

    @Test
    void onlyRealPicturesAreAccepted() {
        approvedShop(owner);
        String images = "/api/rooms/"
                + read(post(owner, "/api/rooms", roomRequest("room", newLink()))).get("id") + "/images";

        upload(owner, images, "<svg onload='alert(1)'/>".getBytes()).expectStatus().isBadRequest();
        upload(owner, images, new byte[0]).expectStatus().isBadRequest();
        upload(owner, images, new byte[1_200_000]).expectStatus().isEqualTo(413);
    }

    @Test
    void anAdminCanDeleteARoom() {
        approvedShop(owner);
        String link = newLink();
        Map<String, Object> room = approve(read(post(owner, "/api/rooms", roomRequest("room", link))));
        delete(owner, "/api/admin/rooms/" + room.get("id")).expectStatus().isForbidden();

        delete(admin, "/api/admin/rooms/" + room.get("id")).expectStatus().isNoContent();

        asGuest(HttpMethod.GET, "/api/rooms/" + link).expectStatus().isNotFound();
        get(owner, "/api/rooms/mine").expectStatus().isOk().expectBody().jsonPath("$.length()").isEqualTo(0);
        read(post(owner, "/api/rooms", roomRequest("room", link)));
    }
}
