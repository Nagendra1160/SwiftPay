package com.swiftpay.ledger_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ledgerOpenApi() {
        return new OpenAPI().info(new Info()
                .title("SwiftPay Ledger Service API")
                .version("v1")
                .description("Consumes PaymentInitiated events, atomically moves funds, "
                        + "emits PaymentCompleted/PaymentFailed, and exposes transaction history."));
    }
}
