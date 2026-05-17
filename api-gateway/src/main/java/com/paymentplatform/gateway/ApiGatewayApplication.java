package com.paymentplatform.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("payment-service", r -> r
                        .path("/api/v1/payments/**")
                        .uri("http://payment-service:8081"))
                .route("notification-service", r -> r
                        .path("/api/v1/notifications/**")
                        .uri("http://notification-service:8082"))
                .route("ai-ops-service", r -> r
                        .path("/api/v1/ai/**")
                        .uri("http://ai-ops-service:8083"))
                .build();
    }
}
