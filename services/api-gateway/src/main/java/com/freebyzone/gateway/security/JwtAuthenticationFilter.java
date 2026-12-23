package com.freebyzone.gateway.security;

import java.io.IOException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.text.ParseException;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.RSADecrypter;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jwt.EncryptedJWT;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER = "Bearer ";

    private final RSAPrivateKey encryptionPrivateKey;
    private final RSAPublicKey signingPublicKey;
    private final DefaultJWTClaimsVerifier<com.nimbusds.jose.proc.SecurityContext> claimsVerifier;

    public JwtAuthenticationFilter(RSAPrivateKey encryptionPrivateKey, RSAPublicKey signingPublicKey,
                                   String issuer, String audience) {
        this.encryptionPrivateKey = encryptionPrivateKey;
        this.signingPublicKey = signingPublicKey;
        this.claimsVerifier = new DefaultJWTClaimsVerifier<>(
                audience,
                new JWTClaimsSet.Builder().issuer(issuer).build(),
                Set.of("sub", "exp", "roles"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER)) {
            try {
                authenticate(readToken(header.substring(BEARER.length())));
            } catch (ParseException | JOSEException | BadJOSEException | RuntimeException ex) {
                SecurityContextHolder.clearContext();
                log.debug("Token rejected: {}", ex.getMessage());
            }
        }
        chain.doFilter(request, response);
    }

    private SignedJWT readToken(String token) throws ParseException, JOSEException, BadJOSEException {
        // 1. Decrypt, with our chosen algorithms only
        EncryptedJWT encrypted = EncryptedJWT.parse(token);
        if (!JWEAlgorithm.RSA_OAEP_256.equals(encrypted.getHeader().getAlgorithm())
                || !EncryptionMethod.A256GCM.equals(encrypted.getHeader().getEncryptionMethod())) {
            throw new BadJOSEException("Encryption algorithm not allowed");
        }
        encrypted.decrypt(new RSADecrypter(encryptionPrivateKey));

        // 2. The content must be a token signed by auth-service
        SignedJWT signed = encrypted.getPayload().toSignedJWT();
        if (signed == null
                || !JWSAlgorithm.RS256.equals(signed.getHeader().getAlgorithm())
                || !signed.verify(new RSASSAVerifier(signingPublicKey))) {
            throw new BadJOSEException("Signature missing or not valid");
        }

        // 3. Check issuer, audience and expiry
        JWTClaimsSet claims = signed.getJWTClaimsSet();
        claimsVerifier.verify(claims, null);
        return signed;
    }

    private void authenticate(SignedJWT token) throws ParseException {
        JWTClaimsSet claims = token.getJWTClaimsSet();
        List<SimpleGrantedAuthority> roles = claims.getStringListClaim("roles").stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(claims.getSubject(), token.serialize(), roles));
        SecurityContextHolder.setContext(context);
    }
}