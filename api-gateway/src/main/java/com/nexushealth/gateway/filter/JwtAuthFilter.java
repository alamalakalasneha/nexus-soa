package com.nexushealth.gateway.filter;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.security.Key;

@Component
public class JwtAuthFilter extends AbstractGatewayFilterFactory<JwtAuthFilter.Config> {

    @Value("${jwt.secret}")
    private String secret;

    public JwtAuthFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                exchange.getResponse().getHeaders().add("Content-Type", "application/json");
                var buffer = exchange.getResponse().bufferFactory()
                        .wrap("{\"error\":\"Missing or invalid Authorization header\"}".getBytes());
                return exchange.getResponse().writeWith(reactor.core.publisher.Mono.just(buffer));
            }
            String token = authHeader.substring(7);
            try {
                Key key = Keys.hmacShaKeyFor(secret.getBytes());
                Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            } catch (JwtException e) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                exchange.getResponse().getHeaders().add("Content-Type", "application/json");
                var buffer = exchange.getResponse().bufferFactory()
                        .wrap("{\"error\":\"Invalid or expired JWT token\"}".getBytes());
                return exchange.getResponse().writeWith(reactor.core.publisher.Mono.just(buffer));
            }
            return chain.filter(exchange);
        };
    }

    public static class Config {}
}
