package tu.somelier.gateway.infrastructure.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", route -> route
                        .path("/api/auth/**")
                        .uri("lb://auth-service"))
                .route("user-service", route -> route
                        .path("/api/users/**")
                        .uri("lb://user-service"))
                .route("wine-service", route -> route
                        .path("/api/wines/**")
                        .uri("lb://wine-service"))
                .route("cellar-service", route -> route
                        .path("/api/cellar/**")
                        .uri("lb://cellar-service"))
                .route("review-service", route -> route
                        .path("/api/reviews/**")
                        .uri("lb://review-service"))
                .build();
    }
}
