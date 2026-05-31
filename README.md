# SwiftPay

An event-driven payments platform built with **Java 21, Spring Boot, Apache Kafka, PostgreSQL and Redis**.

## Architecture

```
                 POST /v1/payments
client ───────────────────────────────►  Transaction Gateway (8080)
                                            │  - idempotency (Redis, 24h TTL)
                                            │  - balance validation (Redis-cached)
                                            │  - persists Payment
                                            ▼
                                   Kafka: payment-initiated
                                            │
                                            ▼
                                       Ledger Service (8081)
                                            │  - atomic debit/credit (PostgreSQL)
                                            │  - records ledger transaction
                                            ▼
                          Kafka: payment-completed / payment-failed
                                            │              │
                                            ▼              ▼
                          Gateway updates Payment status   DLT: payment-initiated.DLT
```

- **Transaction Gateway (Service A)** — accepts payments, enforces idempotency and sender balance, emits `PaymentInitiated`, and consumes results to update payment status.
- **Ledger Service (Service B)** — consumes `PaymentInitiated`, performs the atomic balance transfer, records the transaction, and emits `PaymentCompleted`/`PaymentFailed`. Exposes reporting endpoints.
- **Analytics Service (Service C)** — consumes `PaymentCompleted` into a mock analytics table (stands in for ClickHouse) and exposes real-time volume monitoring at `:8082`.

## Running the whole ecosystem

Everything (infrastructure **and** both apps) is in `docker-compose.yml`:

```bash
docker compose up --build
```

This starts PostgreSQL, Redis, Kafka (KRaft mode, no ZooKeeper), the gateway (`:8080`), the ledger (`:8081`) and the analytics service (`:8082`). The ledger seeds demo accounts `1` and `2` on startup.

### Try it

```bash
curl -i -X POST http://localhost:8080/v1/payments \
  -H "Content-Type: application/json" \
  -d '{"transactionId":"TXN-1","senderId":1,"receiverId":2,"amount":500,"currency":"INR"}'
```

Then query the ledger:

```bash
curl http://localhost:8081/v1/transactions
curl http://localhost:8081/v1/accounts/1
curl http://localhost:8082/v1/analytics/summary
```

## API documentation (Swagger / OpenAPI)

- Gateway:   http://localhost:8080/swagger-ui.html
- Ledger:    http://localhost:8081/swagger-ui.html
- Analytics: http://localhost:8082/swagger-ui.html

## Observability

- Health: `http://localhost:8080/health`, `http://localhost:8081/health` (liveness/readiness probes at `/health/liveness` and `/health/readiness`)
- Metrics: `/metrics`, Prometheus at `/prometheus`
- Structured (ECS JSON) logging to stdout for log aggregation.

## Resilience

- The ledger consumer retries transient failures (3× with 1s backoff) and routes poison/exhausted messages to the **Dead Letter Topic** `payment-initiated.DLT`.
- Idempotency keys (24h TTL) in Redis prevent duplicate processing at the gateway; the ledger consumer is also idempotent (keyed on `transactionId`).

## Build & CI

Each service is an independent Maven module. GitHub Actions (`.github/workflows/build.yml`) runs a matrix over all three services that compiles the code, runs unit + Testcontainers integration tests (`mvn verify`), and builds the Docker image.

```bash
cd transaction-gateway && mvn clean verify
cd ../ledger-service   && mvn clean verify
cd ../analytics-service && mvn clean verify
```

Integration tests use Testcontainers (Postgres, Redis) and an embedded Kafka broker, so a running Docker daemon is required locally; GitHub-hosted runners provide one.

## Performance

A k6 load test (`load-test.js`) drives the gateway; a captured run is in `swiftpay-loadtest.pcapng` (~238 TPS against a 250 TPS target).

```bash
k6 run load-test.js
```
