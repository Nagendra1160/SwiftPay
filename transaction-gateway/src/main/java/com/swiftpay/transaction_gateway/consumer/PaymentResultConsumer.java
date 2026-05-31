package com.swiftpay.transaction_gateway.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftpay.transaction_gateway.common.KafkaTopics;
import com.swiftpay.transaction_gateway.dto.PaymentResultEvent;
import com.swiftpay.transaction_gateway.entity.Payment;
import com.swiftpay.transaction_gateway.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Closes the loop: consumes the ledger's result events and updates the stored
 * payment so {@code GET}/reporting reflects the final outcome.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentResultConsumer {

    private final PaymentRepository paymentRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = {KafkaTopics.PAYMENT_COMPLETED, KafkaTopics.PAYMENT_FAILED},
            groupId = "gateway-result-group")
    @Transactional
    public void onResult(String message) throws Exception {
        PaymentResultEvent event = objectMapper.readValue(message, PaymentResultEvent.class);

        Payment payment = paymentRepository.findByTransactionId(event.transactionId()).orElse(null);
        if (payment == null) {
            log.warn("Received result for unknown transaction: {}", event.transactionId());
            return;
        }

        payment.setStatus(event.status());
        paymentRepository.save(payment);
        log.info("Updated payment txnId={} -> {}", event.transactionId(), event.status());
    }
}
