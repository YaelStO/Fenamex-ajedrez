package mx.femexajedrez.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("auth-service", r -> r
                .path("/api/auth/**")
                .uri("lb://auth-service"))
            .route("member-service", r -> r
                .path("/api/members/**")
                .uri("lb://member-service"))
            .route("rating-service", r -> r
                .path("/api/ratings/**")
                .uri("lb://rating-service"))
            .route("post-service", r -> r
                .path("/api/posts/**")
                .uri("lb://post-service"))
            .route("club-service", r -> r
                .path("/api/clubs/**")
                .uri("lb://club-service"))
            .build();
    }
}
