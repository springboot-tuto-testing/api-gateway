package com.ecommerce.gateway.fallback;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/catalog")
    public Mono<Map<String, Object>> catalogFallback() {
        return Mono.just(Map.of(
                "success", false,
                "error", Map.of("statusCode", HttpStatus.SERVICE_UNAVAILABLE.value(),
                        "message", "Catalog service is temporarily unavailable"),
                "timestamp", Instant.now().toString()));
    }

    @GetMapping("/commerce")
    public Mono<Map<String, Object>> commerceFallback() {
        return Mono.just(Map.of(
                "success", false,
                "error", Map.of("statusCode", HttpStatus.SERVICE_UNAVAILABLE.value(),
                        "message", "Commerce service is temporarily unavailable"),
                "timestamp", Instant.now().toString()));
    }
}
