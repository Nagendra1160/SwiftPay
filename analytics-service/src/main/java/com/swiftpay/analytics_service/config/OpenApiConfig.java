package com.swiftpay.analytics_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI analyticsOpenApi() {
        return new OpenAPI().info(new Info()
                .title("SwiftPay Analytics Service API")
                .version("v1")
                .description("Consumes PaymentCompleted events into a mock analytics table "
                        + "and exposes real-time volume monitoring."));
    }
}
