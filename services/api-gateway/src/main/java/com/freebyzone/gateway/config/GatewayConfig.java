package com.freebyzone.gateway.config;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

import java.net.URI;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import com.freebyzone.gateway.security.TokenRelay;

@Configuration
public class GatewayConfig {

    @Bean
    RouterFunction<ServerResponse> authRoute(ServiceUrls urls) {
        return forward("auth-service", path("/api/auth/**"), urls.auth());
    }

    @Bean
    RouterFunction<ServerResponse> businessRoute(ServiceUrls urls) {
        return forward("business-service",
                path("/api/businesses/**").or(path("/api/rooms/**")),
                urls.business());
    }

    @Bean
    RouterFunction<ServerResponse> offerRoute(ServiceUrls urls) {
        return forward("offer-service", path("/api/offers/**"), urls.offer());
    }

    @Bean
    RouterFunction<ServerResponse> claimRoute(ServiceUrls urls) {
        return forward("claim-service", path("/api/claims/**"), urls.claim());
    }

    @Bean
    RouterFunction<ServerResponse> redemptionRoute(ServiceUrls urls) {
        return forward("redemption-service", path("/api/redemptions/**"), urls.redemption());
    }

    private static RouterFunction<ServerResponse> forward(String id, RequestPredicate paths, URI target) {
        return route(id)
                .route(paths, http())
                .before(uri(target))
                .before(TokenRelay::replaceToken)
                .build();
    }
}
