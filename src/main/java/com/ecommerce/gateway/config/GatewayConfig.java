package com.ecommerce.gateway.config;

import com.ecommerce.gateway.auth.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Value("${CATALOG_SERVICE_URL:http://localhost:3001}")
    private String catalogServiceUrl;

    @Value("${COMMERCE_SERVICE_URL:http://localhost:3002}")
    private String commerceServiceUrl;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()

                // ── Public: Auth routes (no JWT) ─────────────
                .route("auth", r -> r
                        .path("/auth/**")
                        .filters(f -> f.rewritePath("/auth/(?<segment>.*)", "/users/${segment}"))
                        .uri(commerceServiceUrl))

                // ── Catalog: public read (GET) ───────────────
                .route("products-read", r -> r
                        .path("/products/**")
                        .and().method(HttpMethod.GET)
                        .uri(catalogServiceUrl))

                // ── Catalog: write (POST/PUT/DELETE → JWT) ───
                .route("products-write", r -> r
                        .path("/products/**")
                        .and().method(HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE)
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri(catalogServiceUrl))

                .route("categories-read", r -> r
                        .path("/categories/**")
                        .and().method(HttpMethod.GET)
                        .uri(catalogServiceUrl))

                .route("categories-write", r -> r
                        .path("/categories/**")
                        .and().method(HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE)
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri(catalogServiceUrl))

                .route("inventory", r -> r
                        .path("/inventory/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri(catalogServiceUrl))

                // ── Commerce Service routes (JWT required) ───
                .route("cart", r -> r
                        .path("/cart/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri(commerceServiceUrl))

                .route("orders", r -> r
                        .path("/orders/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri(commerceServiceUrl))

                .route("users", r -> r
                        .path("/users/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri(commerceServiceUrl))

                // ── Stripe webhook (no JWT) ──────────────────
                .route("payments-webhook", r -> r
                        .path("/payments/webhook")
                        .uri(commerceServiceUrl))

                .route("payments", r -> r
                        .path("/payments/**")
                        .filters(f -> f.filter(jwtAuthFilter))
                        .uri(commerceServiceUrl))

                .build();
    }
}
