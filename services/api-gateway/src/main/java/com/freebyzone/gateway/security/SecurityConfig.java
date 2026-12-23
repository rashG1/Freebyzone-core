package com.freebyzone.gateway.security;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${freebyzone.security.encryption-private-key}") Resource encryptionPrivateKey,
            @Value("${freebyzone.security.signing-public-key}") Resource signingPublicKey,
            @Value("${freebyzone.security.issuer}") String issuer,
            @Value("${freebyzone.security.audience}") String audience) throws Exception {

        JwtAuthenticationFilter tokenFilter = new JwtAuthenticationFilter(
                readPrivateKey(encryptionPrivateKey), readPublicKey(signingPublicKey), issuer, audience);

        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/actuator/health/**").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/plans", "/api/shops/*", "/api/rooms", "/api/rooms/*", "/api/images/*",
                                "/api/offers", "/api/offers/*").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(tokenFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    private static RSAPrivateKey readPrivateKey(Resource file) throws IOException {
        try (InputStream in = file.getInputStream()) {
            return RsaKeyConverters.pkcs8().convert(in);
        }
    }

    private static RSAPublicKey readPublicKey(Resource file) throws IOException {
        try (InputStream in = file.getInputStream()) {
            return RsaKeyConverters.x509().convert(in);
        }
    }
}