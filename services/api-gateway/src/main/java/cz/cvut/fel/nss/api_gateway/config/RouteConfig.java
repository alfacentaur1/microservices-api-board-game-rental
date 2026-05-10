package cz.cvut.fel.nss.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.GatewayFilterSpec;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
/**
 * @author Matěj Kovařík
 */
public class RouteConfig {

    /**
     * Builds the gateway routes for all backend services.
     *
     * @param builder route builder
     * @return configured route locator
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("userservice-public", r -> r
                        .path("/api/auth/**", "/api/users/register")
                        .uri("lb://user-service"))
                .route("userservice", r -> r
                        .path("/api/users/**", "/api/auth/**")
                        .filters(GatewayFilterSpec::tokenRelay)
                        .uri("lb://user-service"))
                .route("catalogservice", r -> r
                        .path("/api/catalog/**")
                        .filters(GatewayFilterSpec::tokenRelay)
                        .uri("lb://catalog-service"))
                .route("loanservice", r -> r
                        .path("/api/loans/**")
                        .filters(GatewayFilterSpec::tokenRelay)
                        .uri("lb://loan-service"))
                .route("warehouseservice", r -> r
                        .path("/api/warehouse/**")
                        .filters(GatewayFilterSpec::tokenRelay)
                        .uri("lb://warehouse-service"))
                .build();
    }
}