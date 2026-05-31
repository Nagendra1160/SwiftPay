package com.swiftpay.analytics_service.repository;

import com.swiftpay.analytics_service.entity.AnalyticsEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, Long> {

    boolean existsByTransactionId(String transactionId);

    @Query("select coalesce(sum(a.amount), 0) from AnalyticsEvent a")
    BigDecimal totalVolume();

    @Query("select a.currency, count(a), coalesce(sum(a.amount), 0) "
            + "from AnalyticsEvent a group by a.currency")
    List<Object[]> volumeByCurrency();
}
