package com.swiftpay.transaction_gateway.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Result event consumed from {@code payment-completed} / {@code payment-failed}
 * so the gateway can update the stored payment status. Extra fields (amount,
 * currency) are ignored here.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentResultEvent(
        String transactionId,
        String status,
        String reason) {
}
