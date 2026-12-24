package com.freebyzone.gateway.config;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

import java.net.URI;
import java.util.stream.Stream;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import com.freebyzone.gateway.security.TokenRelay;

@Configuration
public class GatewayConfig {

    @Bean
    RouterFunction<ServerResponse> authRoute(ServiceUrls urls) {
        return forward("auth-service", urls.auth(), "/api/auth/**");
    }

    @Bean
    RouterFunction<ServerResponse> coreRoute(ServiceUrls urls) {
        return forward("core-service", urls.core(),
                "/api/plans/**", "/api/shops/**", "/api/rooms/**", "/api/images/**", "/api/offers/**",
                "/api/claims/**", "/api/redemptions/**", "/api/admin/**");
    }

    private static RouterFunction<ServerResponse> forward(String id, URI target, String... paths) {
        return route(id)
                .route(anyOf(paths), http())
                .before(uri(target))
                .before(TokenRelay::replaceToken)
                .build();
    }

    private static RequestPredicate anyOf(String... paths) {
        return Stream.of(paths).map(RequestPredicates::path).reduce(RequestPredicate::or).orElseThrow();
    }
}
