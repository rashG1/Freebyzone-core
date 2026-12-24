package com.freebyzone.core.support;

import com.redis.testcontainers.RedisContainer;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.testcontainers.lifecycle.Startables;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "spring.cache.type=none")
public abstract class IntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @ServiceConnection
    static final RabbitMQContainer RABBIT = new RabbitMQContainer("rabbitmq:4.4-management-alpine");

    @ServiceConnection
    protected static final RedisContainer REDIS = new RedisContainer("redis:8.12-alpine");

    static {
        Startables.deepStart(POSTGRES, RABBIT, REDIS).join();
    }

    protected final UUID admin = UUID.randomUUID();
    protected final UUID owner = UUID.randomUUID();
    protected final UUID customer = UUID.randomUUID();

    @Autowired
    protected JdbcClient jdbc;

    @LocalServerPort
    protected int port;

    private RestTestClient client;

    @DynamicPropertySource
    static void settings(DynamicPropertyRegistry registry) {
        registry.add("freebyzone.tokens.signing-public-key", TestTokens::publicKeyLocation);
    }

    @BeforeEach
    void connect() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    protected RestTestClient.ResponseSpec asGuest(HttpMethod method, String path) {
        return client.method(method).uri(path).exchange();
    }

    protected RestTestClient.ResponseSpec withToken(String token, HttpMethod method, String path, Object body) {
        RestTestClient.RequestBodySpec request = client.method(method).uri(path)
                .header("Authorization", "Bearer " + token);
        return (body == null ? request : request.body(body)).exchange();
    }

    protected RestTestClient.ResponseSpec as(UUID user, HttpMethod method, String path, Object body) {
        return withToken(TestTokens.of(user, user.equals(admin) ? "ADMIN" : "CUSTOMER"), method, path, body);
    }

    protected RestTestClient.ResponseSpec get(UUID user, String path) {
        return as(user, HttpMethod.GET, path, null);
    }

    protected RestTestClient.ResponseSpec post(UUID user, String path, Object body) {
        return as(user, HttpMethod.POST, path, body);
    }

    protected RestTestClient.ResponseSpec put(UUID user, String path, Object body) {
        return as(user, HttpMethod.PUT, path, body);
    }

    protected RestTestClient.ResponseSpec delete(UUID user, String path) {
        return as(user, HttpMethod.DELETE, path, null);
    }

    @SuppressWarnings("unchecked")
    protected static Map<String, Object> read(RestTestClient.ResponseSpec response) {
        return response.expectStatus().is2xxSuccessful().expectBody(Map.class).returnResult().getResponseBody();
    }

    protected static Map<String, Object> shopDetails(String name) {
        return Map.of("name", name, "about", "Coffee and short eats by the lake.",
                "place", "12 Lake Road, Kandy", "phone", "+94771234567");
    }

    protected UUID approvedShop(UUID shopOwner) {
        UUID shopId = UUID.fromString((String) read(post(shopOwner, "/api/shops", shopDetails("Lake Road Cafe"))).get("id"));
        read(post(admin, "/api/admin/shops/" + shopId + "/decision", Map.of("decision", "APPROVE")));
        return shopId;
    }

    protected static String newLink() {
        return "room-" + UUID.randomUUID().toString().substring(0, 13);
    }

    protected static Map<String, Object> roomDetails(String link) {
        return Map.of("name", "Lake Road Lounge", "about", "Our own page with the best offers.",
                "link", link, "color", "LOTUS");
    }

    protected static Map<String, Object> roomRequest(String plan, String link) {
        return Map.of("plan", plan, "room", roomDetails(link));
    }

    protected Map<String, Object> decide(Map<String, Object> room, Map<String, Object> decision) {
        return read(post(admin, "/api/admin/rooms/" + room.get("id") + "/decision", decision));
    }

    protected Map<String, Object> approve(Map<String, Object> room) {
        return decide(room, Map.of("decision", "APPROVE"));
    }

    protected RestTestClient.ResponseSpec upload(UUID user, String path, byte[] picture) {
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", new ByteArrayResource(picture) {
            @Override
            public String getFilename() {
                return "picture.png";
            }
        });
        return client.post().uri(path)
                .header("Authorization", "Bearer " + TestTokens.of(user, "CUSTOMER"))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(form)
                .exchange();
    }

    protected static byte[] picture(int width, int height) {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        try {
            ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "png", result);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return result.toByteArray();
    }

    protected static Map<String, Object> offerDetails(String kind, Integer stock) {
        Instant now = Instant.now();
        Map<String, Object> offer = new HashMap<>(Map.of(
                "kind", kind,
                "category", "DRINKS",
                "title", "Free coffee",
                "about", "Any hot coffee, one cup for each person.",
                "conditions", "One cup for each person.",
                "opensAt", now,
                "closesAt", now.plus(1, ChronoUnit.HOURS),
                "useUntil", now.plus(2, ChronoUnit.HOURS)));
        offer.put("stock", stock);
        if (kind.equals("DRAW")) {
            offer.put("resultsAt", now.plus(2, ChronoUnit.HOURS));
            offer.put("useUntil", now.plus(3, ChronoUnit.DAYS));
        }
        return offer;
    }

    protected static Map<String, Object> with(Map<String, Object> details, String name, Object value) {
        Map<String, Object> changed = new HashMap<>(details);
        changed.put(name, value);
        return changed;
    }

    protected static Map<String, Object> newOffer(Object roomId, Map<String, Object> details) {
        Map<String, Object> request = new HashMap<>();
        request.put("roomId", roomId);
        request.put("offer", details);
        return request;
    }

    protected Map<String, Object> publish(UUID shopOwner, Object roomId, Map<String, Object> details) {
        return offerOf(read(post(shopOwner, "/api/offers", newOffer(roomId, details))));
    }

    @SuppressWarnings("unchecked")
    protected static Map<String, Object> offerOf(Map<String, Object> mine) {
        return (Map<String, Object>) mine.get("offer");
    }

    protected Map<String, Object> openRoom(UUID shopOwner, String plan) {
        return approve(read(post(shopOwner, "/api/rooms", roomRequest(plan, newLink()))));
    }

    protected Map<String, Object> claim(UUID user, Map<String, Object> offer) {
        return read(post(user, "/api/claims", Map.of("offerId", offer.get("id"))));
    }

    protected Map<String, Object> answer(UUID user, Map<String, Object> offer) {
        return read(get(user, "/api/claims/" + offer.get("id")));
    }

    @SuppressWarnings("unchecked")
    protected static Map<String, Object> claimIn(Map<String, Object> answer) {
        return (Map<String, Object>) answer.get("claim");
    }

    protected static UUID idOf(Map<String, Object> item) {
        return UUID.fromString((String) item.get("id"));
    }
}
