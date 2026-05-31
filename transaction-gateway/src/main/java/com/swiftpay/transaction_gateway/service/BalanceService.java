package com.swiftpay.transaction_gateway.service;

import com.swiftpay.transaction_gateway.common.RedisKeys;
import com.swiftpay.transaction_gateway.exception.AccountNotFoundException;
import com.swiftpay.transaction_gateway.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Resolves an account's available balance using a Redis read-through cache.
 * Falls back to the authoritative {@code accounts} table on a cache miss and
 * repopulates the cache. The ledger evicts these keys after every transfer.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BalanceService {

    private final RedisTemplate<String, String> redisTemplate;
    private final AccountRepository accountRepository;

    public BigDecimal getBalance(Long accountId) {
        String key = RedisKeys.balanceKey(accountId);

        String cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return new BigDecimal(cached);
        }

        BigDecimal balance = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId))
                .getBalance();

        redisTemplate.opsForValue().set(key, balance.toPlainString(), RedisKeys.BALANCE_TTL);
        log.debug("Cached balance for account {}: {}", accountId, balance);
        return balance;
    }
}
