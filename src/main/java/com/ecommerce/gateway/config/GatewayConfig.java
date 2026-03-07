package com.ecommerce.gateway.config;

import com.ecommerce.gateway.auth.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()

                // ── Public: Auth routes (no JWT) ─────────────
                .route("auth", r -> r
                        .path("/auth/**")
                        .filters(f -> f.rewritePath("/auth/(?<segment>.*)", "/users/${segment}"))
                        .uri("${COMMERCE_SERVICE_URL:http://localhost:3002}"))

                // ── Catalog: public read (GET) ───────────────
                .route("products-read", r -> r
                        .path("/products/**")
                        .and().method(HttpMethod.GET)
                        .uri("${CATALOG_SERVICE_URL:http://localhost:3001}"))

                // ── Catalog: write (POST/PUT/DELETE → JWT) ───
                .route("products-write", r -> r
                        .path("/products/**")
                        .and().method(HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE)
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri("${CATALOG_SERVICE_URL:http://localhost:3001}"))

                .route("categories-read", r -> r
                        .path("/categories/**")
                        .and().method(HttpMethod.GET)
                        .uri("${CATALOG_SERVICE_URL:http://localhost:3001}"))

                .route("categories-write", r -> r
                        .path("/categories/**")
                        .and().method(HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE)
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri("${CATALOG_SERVICE_URL:http://localhost:3001}"))

                .route("inventory", r -> r
                        .path("/inventory/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri("${CATALOG_SERVICE_URL:http://localhost:3001}"))

                // ── Commerce Service routes (JWT required) ───
                .route("cart", r -> r
                        .path("/cart/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri("${COMMERCE_SERVICE_URL:http://localhost:3002}"))

                .route("orders", r -> r
                        .path("/orders/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri("${COMMERCE_SERVICE_URL:http://localhost:3002}"))

                .route("users", r -> r
                        .path("/users/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri("${COMMERCE_SERVICE_URL:http://localhost:3002}"))

                // ── Stripe webhook (no JWT) ──────────────────
                .route("payments-webhook", r -> r
                        .path("/payments/webhook")
                        .uri("${COMMERCE_SERVICE_URL:http://localhost:3002}"))

                .route("payments", r -> r
                        .path("/payments/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri("${COMMERCE_SERVICE_URL:http://localhost:3002}"))

                .build();
    }
}
