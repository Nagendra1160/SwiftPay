package com.swiftpay.analytics_service.common;

/** Kafka topics consumed by the analytics worker. */
public final class KafkaTopics {

    private KafkaTopics() {
    }

    public static final String PAYMENT_COMPLETED = "payment-completed";
}
