package com.swiftpay.transaction_gateway.common;

import java.time.Duration;

/**
 * Central definition of Redis key prefixes / TTLs so they are not hardcoded
 * throughout the service.
 */
public final class RedisKeys {

    private RedisKeys() {
    }

    /** Prefix for the idempotency marker of a processed transaction. */
    private static final String TXN_PREFIX = "txn:";

    /** Prefix for a cached account balance. */
    private static final String BALANCE_PREFIX = "balance:";

    /** Idempotency window required by the spec: a transactionId is unique for 24h. */
    public static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    /** Short TTL for cached balances so they self-heal if the ledger evicts late. */
    public static final Duration BALANCE_TTL = Duration.ofSeconds(30);

    public static String idempotencyKey(String transactionId) {
        return TXN_PREFIX + transactionId;
    }

    public static String balanceKey(Long accountId) {
        return BALANCE_PREFIX + accountId;
    }
}
