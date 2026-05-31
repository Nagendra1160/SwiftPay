package com.swiftpay.analytics_service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftpay.analytics_service.consumer.AnalyticsConsumer;
import com.swiftpay.analytics_service.dto.PaymentResultEvent;
import com.swiftpay.analytics_service.repository.AnalyticsEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
@EmbeddedKafka(partitions = 1, topics = {"payment-completed"})
@TestPropertySource(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
class AnalyticsServiceIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    AnalyticsConsumer consumer;
    @Autowired
    AnalyticsEventRepository repository;
    @Autowired
    ObjectMapper objectMapper;

    @Test
    void recordsCompletedPaymentAndAggregatesVolumeIdempotently() throws Exception {
        String json = objectMapper.writeValueAsString(
                new PaymentResultEvent("TXN-IT-1", "COMPLETED", null, new BigDecimal("500"), "INR"));

        consumer.consume(json);
        consumer.consume(json); // duplicate -> ignored

        assertEquals(1L, repository.count());
        assertEquals(0, repository.totalVolume().compareTo(new BigDecimal("500")));
    }
}
