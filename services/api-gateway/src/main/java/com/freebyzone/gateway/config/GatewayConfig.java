package com.freebyzone.gateway.config;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import  springframework.context.annotation.Configuration;

public class GatewayConfig {

    @Bean
    RouterFunction<ServerResponse> authroute(ServiceUrls urls) {
        return route("auth-service").route(path("/api/auth/**"),http())
                .before(uri(urls.auth))
                .build();

    }

}
