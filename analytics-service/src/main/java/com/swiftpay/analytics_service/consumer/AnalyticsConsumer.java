package com.swiftpay.analytics_service.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftpay.analytics_service.common.KafkaTopics;
import com.swiftpay.analytics_service.dto.PaymentResultEvent;
import com.swiftpay.analytics_service.entity.AnalyticsEvent;
import com.swiftpay.analytics_service.repository.AnalyticsEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consumes PaymentCompleted events and writes them to the mock analytics table
 * for real-time volume monitoring. Idempotent on transactionId.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsConsumer {

    private final AnalyticsEventRepository repository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaTopics.PAYMENT_COMPLETED, groupId = "analytics-group")
    @Transactional
    public void consume(String message) throws Exception {
        PaymentResultEvent event = objectMapper.readValue(message, PaymentResultEvent.class);

        if (repository.existsByTransactionId(event.transactionId())) {
            log.debug("Analytics already recorded for {}", event.transactionId());
            return;
        }

        AnalyticsEvent record = new AnalyticsEvent();
        record.setTransactionId(event.transactionId());
        record.setAmount(event.amount());
        record.setCurrency(event.currency());
        repository.save(record);

        log.info("Recorded analytics event: txnId={} amount={} {}",
                event.transactionId(), event.amount(), event.currency());
    }
}
