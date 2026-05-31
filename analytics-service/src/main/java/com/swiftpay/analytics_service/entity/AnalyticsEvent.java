package com.swiftpay.analytics_service.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Mock analytics/OLAP table. One row per completed payment, used for real-time
 * volume monitoring. (Stands in for a ClickHouse table.)
 */
@Entity
@Table(name = "analytics_events",
        uniqueConstraints = @UniqueConstraint(columnNames = "transactionId"))
@Data
public class AnalyticsEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String transactionId;

    private BigDecimal amount;
    private String currency;

    private LocalDateTime recordedAt = LocalDateTime.now();
}
