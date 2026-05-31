package com.swiftpay.analytics_service.controller;

import com.swiftpay.analytics_service.entity.AnalyticsEvent;
import com.swiftpay.analytics_service.repository.AnalyticsEventRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Real-time volume monitoring endpoints. */
@RestController
@RequestMapping("/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Real-time payment volume monitoring")
public class AnalyticsController {

    private final AnalyticsEventRepository repository;

    @Operation(summary = "Aggregate volume summary (total count, total volume, per-currency)")
    @GetMapping("/summary")
    public Map<String, Object> summary() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalTransactions", repository.count());
        result.put("totalVolume", repository.totalVolume());

        Map<String, Object> byCurrency = new LinkedHashMap<>();
        for (Object[] row : repository.volumeByCurrency()) {
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", row[1]);
            stats.put("volume", (BigDecimal) row[2]);
            String currency = (String) row[0];

            if (currency == null) {
                currency = "UNKNOWN";
            }

            byCurrency.put(currency, stats);
        }
        result.put("byCurrency", byCurrency);
        return result;
    }

    @Operation(summary = "List recorded analytics events")
    @GetMapping("/events")
    public List<AnalyticsEvent> events() {
        return repository.findAll();
    }
}
