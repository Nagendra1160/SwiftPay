package com.swiftpay.ledger_service.config;

import com.swiftpay.ledger_service.entity.Account;
import com.swiftpay.ledger_service.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds demo accounts so the happy path / load test can run out of the box.
 * Only creates accounts that don't already exist (idempotent on restart).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;

    @Override
    public void run(String... args) {
        seed(1L, new BigDecimal("1000000000000"));
        seed(2L, new BigDecimal("1000000000000"));
    }

    private void seed(Long accountId, BigDecimal balance) {
        if (!accountRepository.existsById(accountId)) {
            accountRepository.save(new Account(accountId, balance));
            log.info("Seeded account {} with balance {}", accountId, balance);
        }
    }
}
