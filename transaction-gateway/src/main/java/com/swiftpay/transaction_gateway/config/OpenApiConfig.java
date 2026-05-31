package com.swiftpay.transaction_gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI transactionGatewayOpenApi() {
        return new OpenAPI().info(new Info()
                .title("SwiftPay Transaction Gateway API")
                .version("v1")
                .description("Accepts payment requests, enforces idempotency and balance checks, "
                        + "and emits PaymentInitiated events."));
    }
}
