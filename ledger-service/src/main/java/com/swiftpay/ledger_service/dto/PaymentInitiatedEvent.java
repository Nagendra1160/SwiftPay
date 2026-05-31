package com.swiftpay.ledger_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Incoming event consumed from {@code payment-initiated}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentInitiatedEvent(
        String transactionId,
        Long senderId,
        Long receiverId,
        BigDecimal amount,
        String currency) {
}
