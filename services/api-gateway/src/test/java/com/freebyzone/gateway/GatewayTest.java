package com.freebyzone.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import com.freebyzone.gateway.support.TestTokens;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class GatewayTest {

    private static final HttpServer AUTH = service("auth");
    private static final HttpServer CORE = service("core");

    @LocalServerPort
    private int port;

    private RestTestClient client;

    @DynamicPropertySource
    static void settings(DynamicPropertyRegistry registry) {
        registry.add("freebyzone.services.auth", () -> "http://localhost:" + AUTH.getAddress().getPort());
        registry.add("freebyzone.services.core", () -> "http://localhost:" + CORE.getAddress().getPort());
        registry.add("freebyzone.security.signing-public-key", TestTokens::signingPublicKey);
        registry.add("freebyzone.security.encryption-private-key", TestTokens::encryptionPrivateKey);
    }

    @AfterAll
    static void stop() {
        AUTH.stop(0);
        CORE.stop(0);
    }

    @BeforeEach
    void connect() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/plans", "/api/shops/1", "/api/rooms", "/api/rooms/lotus-cafe", "/api/images/1",
            "/api/offers?kind=DRAW&page=1", "/api/offers/1"})
    void everyoneCanLookAround(String path) {
        assertThat(answer(HttpMethod.GET, path, null)).isEqualTo("core GET " + path + " no token");
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/claims", "/api/redemptions/visits", "/api/admin/summary", "/api/rooms/1/images/2"})
    void privatePagesNeedALogin(String path) {
        client.get().uri(path).exchange().expectStatus().isUnauthorized();
    }

    @ParameterizedTest
    @ValueSource(strings = {"/actuator/health", "/actuator/health/liveness", "/actuator/health/readiness"})
    void healthChecksNeedNoLogin(String path) {
        client.get().uri(path).exchange().expectStatus().isOk();
    }

    @Test
    void changesNeedALogin() {
        client.post().uri("/api/offers").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void servicesReceiveOnlyTheSignedToken() {
        String signed = TestTokens.signed(Duration.ofMinutes(10));
        assertThat(answer(HttpMethod.GET, "/api/claims", TestTokens.encrypt(signed)))
                .isEqualTo("core GET /api/claims Bearer " + signed);
        assertThat(answer(HttpMethod.GET, "/api/auth/me", TestTokens.encrypt(signed)))
                .isEqualTo("auth GET /api/auth/me Bearer " + signed);
    }

    @Test
    void badTokensAreRefused() {
        String open = TestTokens.signed(Duration.ofMinutes(10));
        String expired = TestTokens.encrypt(TestTokens.signed(Duration.ofMinutes(-5)));
        String stranger = TestTokens.encrypt(TestTokens.signedByStranger());
        for (String token : new String[] {open, expired, stranger, "nonsense"}) {
            client.get().uri("/api/claims").header("Authorization", "Bearer " + token).exchange()
                    .expectStatus().isUnauthorized();
        }
    }

    @Test
    void picturesPassThroughUnchanged() {
        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", new ByteArrayResource("a small picture".getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return "shop.png";
            }
        });
        String received = client.post().uri("/api/rooms/1/images")
                .header("Authorization", "Bearer " + TestTokens.encrypt(TestTokens.signed(Duration.ofMinutes(10))))
                .contentType(MediaType.MULTIPART_FORM_DATA).body(form).exchange()
                .expectStatus().isOk().expectBody(String.class).returnResult().getResponseBody();
        assertThat(received).contains("filename=\"shop.png\"").contains("a small picture");
    }

    private String answer(HttpMethod method, String path, String token) {
        RestTestClient.RequestBodySpec request = client.method(method).uri(path);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return request.exchange().expectStatus().isOk().expectBody(String.class).returnResult().getResponseBody();
    }

    private static HttpServer service(String name) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            server.createContext("/", exchange -> repeat(name, exchange));
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void repeat(String name, HttpExchange exchange) throws IOException {
        String token = Objects.requireNonNullElse(exchange.getRequestHeaders().getFirst("Authorization"), "no token");
        String sent = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String answer = name + " " + exchange.getRequestMethod() + " " + exchange.getRequestURI() + " " + token + sent;
        byte[] body = answer.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain");
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
