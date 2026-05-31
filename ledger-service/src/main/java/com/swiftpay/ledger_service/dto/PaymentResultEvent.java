package com.swiftpay.ledger_service.dto;

import java.math.BigDecimal;

/**
 * Outgoing event emitted to {@code payment-completed} / {@code payment-failed}.
 * Carries amount/currency so downstream consumers (e.g. analytics) can do
 * volume monitoring without calling back.
 */
public record PaymentResultEvent(
        String transactionId,
        String status,
        String reason,
        BigDecimal amount,
        String currency) {
}
