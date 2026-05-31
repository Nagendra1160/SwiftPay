package com.swiftpay.analytics_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** PaymentCompleted event consumed for analytics. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentResultEvent(
        String transactionId,
        String status,
        String reason,
        BigDecimal amount,
        String currency) {
}
