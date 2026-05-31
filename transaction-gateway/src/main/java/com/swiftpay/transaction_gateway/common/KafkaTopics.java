package com.swiftpay.transaction_gateway.common;

/**
 * Central definition of Kafka topic names so they are not hardcoded
 * across producers, consumers and topic configuration.
 */
public final class KafkaTopics {

    private KafkaTopics() {
    }

    /** Emitted by the gateway when a payment is accepted and persisted. */
    public static final String PAYMENT_INITIATED = "payment-initiated";

    /** Emitted by the ledger once funds have been transferred successfully. */
    public static final String PAYMENT_COMPLETED = "payment-completed";

    /** Emitted by the ledger when the transfer cannot be completed. */
    public static final String PAYMENT_FAILED = "payment-failed";
}
