package com.paymentplatform.payment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8081")
                                .description("Local Development"),
                        new Server()
                                .url("http://payment-service:8081")
                                .description("Docker Compose Environment")
                ))
                .info(new Info()
                        .title("Payment Service API")
                        .version("1.0.0")
                        .description("Payment processing microservice with idempotency, retry handling, and event streaming")
                        .contact(new Contact()
                                .name("Payment Platform Team")
                                .email("dev@paymentplatform.com")
                        )
                        .license(new License()
                                .name("Proprietary")
                                .url("https://github.com/karanvig/PayPilot")
                        )
                );
    }
}
