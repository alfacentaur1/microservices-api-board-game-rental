package cz.cvut.fel.nss.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()

                // ── User Service (mapped to /api/users and /api/auth) ──
                .route("userservice", r -> r
                        .path("/api/users/**", "/api/auth/**")
                        //lb - load balancer, without port
                        //eureka lb
                        .uri("lb://user-service"))

                // ── Catalog Service (mapped to /api/catalog) ───────────
                // This covers /api/catalog/categories, /api/catalog/board-games, etc.
                .route("catalogservice", r -> r
                        .path("/api/catalog/**")
                        .uri("lb://catalog-service"))

                // ── Loan Service ───────────────────────────────────────
                .route("loanservice", r -> r
                        .path("/api/loans/**")
                        .uri("lb://loan-service"))

                // ── Warehouse Service ──────────────────────────────────
                .route("warehouseservice", r -> r
                        .path("/api/warehouse/**")
                        .uri("lb://warehouse-service"))

                .build();
    }
}
