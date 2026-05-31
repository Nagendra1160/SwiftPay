package com.swiftpay.ledger_service.common;

/** Central definition of Kafka topic names shared by consumer/producer/config. */
public final class KafkaTopics {

    private KafkaTopics() {
    }

    public static final String PAYMENT_INITIATED = "payment-initiated";
    public static final String PAYMENT_COMPLETED = "payment-completed";
    public static final String PAYMENT_FAILED = "payment-failed";

    /** Dead Letter Topic for payment-initiated events that exhaust retries. */
    public static final String PAYMENT_INITIATED_DLT = "payment-initiated.DLT";
}
