package com.swiftpay.transaction_gateway.dto;

import com.swiftpay.transaction_gateway.entity.Payment;

import java.math.BigDecimal;

/**
 * Structured event published on {@code payment-initiated}. Carries all fields
 * the ledger needs to perform the transfer (replaces the old free-text string).
 */
public record PaymentInitiatedEvent(
        String transactionId,
        Long senderId,
        Long receiverId,
        BigDecimal amount,
        String currency) {

    public static PaymentInitiatedEvent from(Payment p) {
        return new PaymentInitiatedEvent(
                p.getTransactionId(), p.getSenderId(), p.getReceiverId(), p.getAmount(), p.getCurrency());
    }
}
