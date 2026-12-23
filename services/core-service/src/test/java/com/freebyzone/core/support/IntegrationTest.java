package com.freebyzone.core.support;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public abstract class IntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    static {
        POSTGRES.start();
    }

    protected final UUID admin = UUID.randomUUID();
    protected final UUID owner = UUID.randomUUID();
    protected final UUID customer = UUID.randomUUID();

    @Autowired
    protected JdbcClient jdbc;

    @LocalServerPort
    private int port;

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
}
