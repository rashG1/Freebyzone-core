package com.freebyzone.core;

import com.freebyzone.core.support.IntegrationTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;

class HealthTest extends IntegrationTest {

    @ParameterizedTest
    @ValueSource(strings = {"/actuator/health", "/actuator/health/liveness", "/actuator/health/readiness"})
    void healthChecksNeedNoLogin(String path) {
        asGuest(HttpMethod.GET, path).expectStatus().isOk();
    }
}
