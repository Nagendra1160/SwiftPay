package com.swiftpay.transaction_gateway.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftpay.transaction_gateway.common.KafkaTopics;
import com.swiftpay.transaction_gateway.dto.PaymentInitiatedEvent;
import com.swiftpay.transaction_gateway.entity.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishPaymentInitiated(Payment payment) {
        try {
            PaymentInitiatedEvent event = PaymentInitiatedEvent.from(payment);
            String message = objectMapper.writeValueAsString(event);

            // Key by transactionId so all events for one transaction land on the same partition (ordering).
            kafkaTemplate.send(KafkaTopics.PAYMENT_INITIATED, payment.getTransactionId(), message);

            log.info("Published PaymentInitiated event: txnId={}", payment.getTransactionId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize PaymentInitiated event for txnId={}", payment.getTransactionId(), e);
            throw new IllegalStateException("Unable to publish payment event", e);
        }
    }
}
