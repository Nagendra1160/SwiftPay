package com.swiftpay.ledger_service;

import com.swiftpay.ledger_service.dto.PaymentInitiatedEvent;
import com.swiftpay.ledger_service.dto.PaymentResultEvent;
import com.swiftpay.ledger_service.entity.Account;
import com.swiftpay.ledger_service.repository.AccountRepository;
import com.swiftpay.ledger_service.service.LedgerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
@EmbeddedKafka(partitions = 1, topics = {"payment-initiated", "payment-completed", "payment-failed"})
@TestPropertySource(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
class LedgerServiceIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");
    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7").withExposedPorts(6379);

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    LedgerService ledgerService;
    @Autowired
    AccountRepository accountRepository;

    @BeforeEach
    void resetAccounts() {
        accountRepository.save(new Account(100L, new BigDecimal("1000")));
        accountRepository.save(new Account(200L, new BigDecimal("0")));
    }

    private static PaymentInitiatedEvent event(String txnId, long sender, long receiver, String amount) {
        return new PaymentInitiatedEvent(txnId, sender, receiver, new BigDecimal(amount), "INR");
    }

    private BigDecimal balanceOf(long id) {
        return accountRepository.findById(id).orElseThrow().getBalance();
    }

    @Test
    void transfersFundsAtomicallyOnSuccess() {
        PaymentResultEvent result = ledgerService.process(event("L-OK", 100, 200, "300"));

        assertEquals("COMPLETED", result.status());
        assertEquals(0, balanceOf(100).compareTo(new BigDecimal("700")));
        assertEquals(0, balanceOf(200).compareTo(new BigDecimal("300")));
    }

    @Test
    void failsAndLeavesBalancesUntouchedOnInsufficientFunds() {
        PaymentResultEvent result = ledgerService.process(event("L-INSUF", 100, 200, "99999"));

        assertEquals("FAILED", result.status());
        assertTrue(result.reason().contains("Insufficient"));
        assertEquals(0, balanceOf(100).compareTo(new BigDecimal("1000")));
        assertEquals(0, balanceOf(200).compareTo(new BigDecimal("0")));
    }

    @Test
    void failsOnUnknownReceiverWithoutDebiting() {
        PaymentResultEvent result = ledgerService.process(event("L-NORCV", 100, 999, "100"));

        assertEquals("FAILED", result.status());
        assertTrue(result.reason().contains("receiver"));
        assertEquals(0, balanceOf(100).compareTo(new BigDecimal("1000")));
    }

    @Test
    void isIdempotentOnDuplicateEvent() {
        ledgerService.process(event("L-IDEM", 100, 200, "100"));
        PaymentResultEvent second = ledgerService.process(event("L-IDEM", 100, 200, "100"));

        assertEquals("COMPLETED", second.status());
        // Debited exactly once.
        assertEquals(0, balanceOf(100).compareTo(new BigDecimal("900")));
    }
}
