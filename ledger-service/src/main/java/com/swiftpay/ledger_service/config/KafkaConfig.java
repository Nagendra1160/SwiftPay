package com.swiftpay.ledger_service.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.swiftpay.ledger_service.common.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Kafka resilience: retry transient failures with a fixed backoff, then route
 * exhausted / non-retryable (poison) messages to a Dead Letter Topic.
 */
@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic paymentInitiatedTopic() {
        return TopicBuilder.name(KafkaTopics.PAYMENT_INITIATED).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic paymentCompletedTopic() {
        return TopicBuilder.name(KafkaTopics.PAYMENT_COMPLETED).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic paymentFailedTopic() {
        return TopicBuilder.name(KafkaTopics.PAYMENT_FAILED).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic paymentInitiatedDltTopic() {
        return TopicBuilder.name(KafkaTopics.PAYMENT_INITIATED_DLT).partitions(1).replicas(1).build();
    }

    /**
     * Picked up automatically by Spring Boot's Kafka listener container factory.
     * Retries 3 times with a 1s backoff; failures that still aren't resolved are
     * published to {@code <topic>.DLT}. Deserialization errors are treated as
     * non-retryable and sent straight to the DLT.
     */
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate);
        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 3L));
        handler.addNotRetryableExceptions(JsonProcessingException.class);
        return handler;
    }
}
