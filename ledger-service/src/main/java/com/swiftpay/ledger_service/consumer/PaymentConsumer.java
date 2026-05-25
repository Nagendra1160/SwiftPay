package com.swiftpay.ledger_service.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentConsumer {

    @KafkaListener(
            topics = "payment-initiated",
            groupId = "ledger-group"
    )
    public void consume(String message) {

        log.info("Received payment event from Kafka: {}", message);
    }
}