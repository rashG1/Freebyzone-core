package com.freebyzone.auth.support;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.lifecycle.Startables;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "freebyzone.auth.sms-provider=screen")
public abstract class IntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @ServiceConnection
    static final RabbitMQContainer RABBIT = new RabbitMQContainer("rabbitmq:4.4-management-alpine");

    static {
        Startables.deepStart(POSTGRES, RABBIT).join();
    }

    protected final String password = UUID.randomUUID().toString();

    @Autowired
    protected JdbcClient jdbc;

    @LocalServerPort
    private int port;

    private RestTestClient client;

    @DynamicPropertySource
    static void keys(DynamicPropertyRegistry registry) {
        registry.add("freebyzone.auth.signing-private-key", TestKeys::signingPrivateKey);
        registry.add("freebyzone.auth.encryption-public-key", TestKeys::encryptionPublicKey);
    }

    @BeforeEach
    void connect() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    protected RestTestClient.ResponseSpec send(HttpMethod method, String path, Person person, Object body) {
        RestTestClient.RequestBodySpec request = client.method(method).uri(path);
        if (person != null) {
            request.header("Authorization", "Bearer " + TestKeys.openAsGateway(person.accessToken()));
        }
        return (body == null ? request : request.body(body)).exchange();
    }

    protected Person join(String name) {
        String phone = "+9477" + ThreadLocalRandom.current().nextInt(1_000_000, 10_000_000);
        String message = (String) read(send(HttpMethod.POST, "/api/auth/register/code", null, Map.of("phone", phone)))
                .get("testMessage");
        String code = message.replaceAll("\\D", "");
        Map<String, Object> tokens = read(send(HttpMethod.POST, "/api/auth/register", null,
                Map.of("phone", phone, "code", code, "name", name, "password", password)));
        return person(phone, tokens);
    }

    protected Person login(String phone) {
        return person(phone, read(send(HttpMethod.POST, "/api/auth/login", null,
                Map.of("phone", phone, "password", password))));
    }

    protected Person admin() {
        Person joined = join("Admin");
        jdbc.sql("INSERT INTO user_roles (user_id, role) VALUES (?, 'ADMIN')").param(joined.id()).update();
        return login(joined.phone());
    }

    protected Person person(String phone, Map<String, Object> tokens) {
        UUID id = jdbc.sql("SELECT id FROM users WHERE phone = ?").param(phone).query(UUID.class).single();
        return new Person(id, phone, (String) tokens.get("accessToken"), (String) tokens.get("refreshToken"));
    }

    protected static Map<String, Object> read(RestTestClient.ResponseSpec response) {
        return response.expectStatus().is2xxSuccessful()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {
                }).returnResult().getResponseBody();
    }

    public record Person(UUID id, String phone, String accessToken, String refreshToken) {
    }
}
