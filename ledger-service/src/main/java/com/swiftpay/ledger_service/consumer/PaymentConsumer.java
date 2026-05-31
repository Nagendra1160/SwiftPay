package com.swiftpay.ledger_service.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swiftpay.ledger_service.common.KafkaTopics;
import com.swiftpay.ledger_service.dto.PaymentInitiatedEvent;
import com.swiftpay.ledger_service.dto.PaymentResultEvent;
import com.swiftpay.ledger_service.service.LedgerEventProducer;
import com.swiftpay.ledger_service.service.LedgerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentConsumer {

    private final LedgerService ledgerService;
    private final LedgerEventProducer eventProducer;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaTopics.PAYMENT_INITIATED, groupId = "ledger-group")
    public void consume(String message) throws Exception {
        log.info("Received payment event: {}", message);

        // A parse failure here is non-retryable (a poison message) and will be
        // routed to the DLT by the configured error handler.
        PaymentInitiatedEvent event = objectMapper.readValue(message, PaymentInitiatedEvent.class);

        // The transfer commits inside LedgerService; the result is emitted after commit.
        PaymentResultEvent result = ledgerService.process(event);
        eventProducer.publishResult(result);
    }
}
