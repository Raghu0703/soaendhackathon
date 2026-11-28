package com.bibliotech.gateway.filter;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class JwtAuthenticationFilterTest {

    private static final String SECRET = "bibliotech-super-secret-key-for-jwt-signing-must-be-long-enough-256bits";

    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter();

    @Test
    void publicAuthEndpointPassesThroughWithoutToken() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/auth/login").build());
        AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
        GatewayFilterChain chain = next -> {
            forwarded.set(next);
            return Mono.empty();
        };
        filter.filter(exchange, chain).block();

        assertNotNull(forwarded.get());
        assertNull(exchange.getResponse().getStatusCode());
    }

    @Test
    void protectedEndpointRejectsMissingAuthorizationHeader() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/books").build());
        GatewayFilterChain chain = next -> Mono.empty();

        filter.filter(exchange, chain).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void validTokenReplacesSpoofedIdentityHeaders() {
        String token = Jwts.builder()
                .subject("reader@example.com")
                .claim("userId", 42L)
                .claim("role", "STUDENT")
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/books")
                        .header("Authorization", "Bearer " + token)
                        .header("X-User-Id", "999")
                        .header("X-User-Role", "ADMIN")
                        .header("X-User-Email", "spoofed@example.com")
                        .build());
        AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
        GatewayFilterChain chain = next -> {
            forwarded.set(next);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertNotNull(forwarded.get());
        assertEquals("42", forwarded.get().getRequest().getHeaders().getFirst("X-User-Id"));
        assertEquals("STUDENT", forwarded.get().getRequest().getHeaders().getFirst("X-User-Role"));
        assertEquals("reader@example.com", forwarded.get().getRequest().getHeaders().getFirst("X-User-Email"));
    }
}