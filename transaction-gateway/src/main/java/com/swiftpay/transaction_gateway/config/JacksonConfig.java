package com.swiftpay.transaction_gateway.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Boot 4 auto-configures a Jackson 3 ({@code tools.jackson}) mapper, so
 * we provide an explicit Jackson 2 {@link ObjectMapper} for the Kafka
 * producer/consumer code that serializes our event DTOs.
 */
@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.findAndRegisterModules();
        return mapper;
    }
}
