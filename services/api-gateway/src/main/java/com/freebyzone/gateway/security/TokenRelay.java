package com.freebyzone.gateway.security;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.function.ServerRequest;

public final class TokenRelay {

    private TokenRelay() {
    }

    public static ServerRequest replaceToken(ServerRequest request) {
        return ServerRequest.from(request).headers(TokenRelay::replaceToken).build();
    }

    private static void replaceToken(HttpHeaders headers) {
        headers.remove(HttpHeaders.AUTHORIZATION);
        if (SecurityContextHolder.getContext().getAuthentication() instanceof UsernamePasswordAuthenticationToken user
                && user.getCredentials() instanceof String signedToken) {
            headers.setBearerAuth(signedToken);
        }
    }
}
