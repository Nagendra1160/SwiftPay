package com.swiftpay.transaction_gateway.service;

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

    public void publishPaymentEvent(Payment payment) {

        try {

            String message =
                    "TXN_ID=" + payment.getTransactionId()
                            + ", AMOUNT=" + payment.getAmount()
                            + ", STATUS=" + payment.getStatus();

            kafkaTemplate.send("payment-initiated", message);

            log.info("Payment event published to Kafka: {}", message);

        } catch (Exception e) {

            log.error("Error publishing Kafka event", e);
        }
    }
}