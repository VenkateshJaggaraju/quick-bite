package com.quickchaat.apigateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private final SecretKey key;

    public JwtAuthFilter(@Value("${quickchaat.jwt.secret}") String secret){
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (path.startsWith("/internal/")) {
            exchange.getResponse().setStatusCode(HttpStatus.NOT_FOUND);
            return exchange.getResponse().setComplete();
        }

        // Browser CORS preflight requests never carry the application's bearer token.
        // CorsWebFilter answers browser preflights before they reach this gateway filter.
        if (HttpMethod.OPTIONS.equals(request.getMethod())) {
            return chain.filter(exchange);
        }

        var builder = request.mutate().headers(header -> {
            header.remove("X-User-Id");
            header.remove("X-User-Role");
        });

//        @Nullable String authHeader = request.getHeaders().getFirst("Authorization");
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                Claims claims = Jwts.parser()
                        .verifyWith(key)
                        .build()
                        .parseSignedClaims(authHeader.substring(7))
                        .getPayload();

                builder.header("X-User-Id", claims.getSubject())
                        .header("X-User-Role", claims.get("role", String.class));
            } catch (Exception exception) {
                if (!isPublic(request.getMethod(), path)){
                    exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                    return exchange.getResponse().setComplete();
                }
            }
        } else if (!isPublic(request.getMethod(), path)){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        return chain.filter(exchange.mutate()
                .request(builder.build()
                )
                .build());
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private boolean isPublic(HttpMethod method, String path){
        if (path.startsWith("/api/auth/") || path.startsWith("/api/payments/webhooks/"))
            return true;

        if (HttpMethod.GET.equals(method)){
            if (path.startsWith("/api/restaurants/owner/"))
                return false;
            return path.startsWith("/api/restaurants") || path.startsWith("/api/menu-items");
        }
        return false;
    }
}
