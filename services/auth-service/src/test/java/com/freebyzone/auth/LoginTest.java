package com.freebyzone.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.client.RestTestClient;

import com.freebyzone.auth.support.IntegrationTest;

class LoginTest extends IntegrationTest {

    @Test
    void aNewCustomerJoinsAndLogsIn() {
        Person nimali = join("Nimali");

        assertThat(read(send(HttpMethod.GET, "/api/auth/me", login(nimali.phone()), null)))
                .containsEntry("name", "Nimali").containsEntry("roles", List.of("CUSTOMER"));
        send(HttpMethod.POST, "/api/auth/login", null, Map.of("phone", nimali.phone(), "password", "wrong-password"))
                .expectStatus().isUnauthorized();
        send(HttpMethod.GET, "/api/auth/me", null, null).expectStatus().isUnauthorized();
    }

    @Test
    void aStolenRefreshTokenEndsTheSession() {
        Person nimali = join("Nimali");
        Person renewed = person(nimali.phone(), read(refresh(nimali)));

        refresh(nimali).expectStatus().isUnauthorized();
        refresh(renewed).expectStatus().isUnauthorized();
    }

    @Test
    void loggingOutEndsTheSession() {
        Person nimali = join("Nimali");
        send(HttpMethod.POST, "/api/auth/logout", null, Map.of("refreshToken", nimali.refreshToken()))
                .expectStatus().isNoContent();
        refresh(nimali).expectStatus().isUnauthorized();
    }

    private RestTestClient.ResponseSpec refresh(Person person) {
        return send(HttpMethod.POST, "/api/auth/refresh", null, Map.of("refreshToken", person.refreshToken()));
    }
}
