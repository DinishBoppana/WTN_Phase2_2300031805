package com.upms.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    private static final String CORRELATION_HEADER = "X-Correlation-Id";
    private final SecretKey signingKey;

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/v1/auth/login",
            "/api/v1/auth/register",
            "/api/v1/auth/refresh",
            "/api/v1/departments",
            "/actuator",
            "/v3/api-docs",
            "/swagger-ui"
    );

    public JwtGatewayFilter(@Value("${upms.jwt.secret}") String secret) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        String correlationId = request.getHeaders().getFirst(CORRELATION_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        final String corrId = correlationId;
        ServerHttpRequest.Builder mutated = request.mutate().header(CORRELATION_HEADER, corrId);
        exchange.getResponse().getHeaders().set(CORRELATION_HEADER, corrId);

        if (HttpMethod.OPTIONS.equals(request.getMethod()) || isPublicPath(path, request.getMethod())) {
            return chain.filter(exchange.mutate().request(mutated.build()).build());
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange.getResponse(), corrId, "Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7).trim();
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (!"access".equals(claims.get("type", String.class)) || claims.getExpiration().before(new Date())) {
                return unauthorized(exchange.getResponse(), corrId, "Access token expired or invalid");
            }

            mutated.header("X-User-Id", String.valueOf(claims.get("userId")))
                    .header("X-User-Email", claims.getSubject())
                    .header("X-User-Role", String.valueOf(claims.get("role")));
        } catch (JwtException | IllegalArgumentException ex) {
            return unauthorized(exchange.getResponse(), corrId, "Invalid JWT token");
        }

        return chain.filter(exchange.mutate().request(mutated.build()).build());
    }

    private boolean isPublicPath(String path, HttpMethod method) {
        if (path.startsWith("/api/v1/departments") && HttpMethod.GET.equals(method)) {
            return true;
        }
        return PUBLIC_PATHS.stream().anyMatch(p -> !p.equals("/api/v1/departments") && path.startsWith(p));
    }

    private Mono<Void> unauthorized(ServerHttpResponse response, String correlationId, String message) {
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"success\":false,\"message\":\"" + message + "\",\"correlationId\":\"" + correlationId +
                "\",\"timestamp\":\"" + Instant.now() + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
