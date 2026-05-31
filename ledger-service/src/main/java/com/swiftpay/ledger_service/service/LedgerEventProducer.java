package com.swiftpay.ledger_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftpay.ledger_service.common.KafkaTopics;
import com.swiftpay.ledger_service.dto.PaymentResultEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/** Publishes PaymentCompleted / PaymentFailed events back to Kafka. */
@Service
@RequiredArgsConstructor
@Slf4j
public class LedgerEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishResult(PaymentResultEvent event) {
        String topic = "COMPLETED".equals(event.status())
                ? KafkaTopics.PAYMENT_COMPLETED
                : KafkaTopics.PAYMENT_FAILED;
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, event.transactionId(), message);
            log.info("Published {} event: txnId={}", event.status(), event.transactionId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize result event for txnId={}", event.transactionId(), e);
            throw new IllegalStateException("Unable to publish result event", e);
        }
    }
}
