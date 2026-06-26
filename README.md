# payments-service

> Idempotent payment processing API — Java 21 · Spring Boot 3 · Production-grade patterns

## Overview

Processes payment requests with end-to-end idempotency guarantees. Clients can safely retry on network failure without risk of duplicate charges — a critical property for payment systems operating over unreliable networks.

**Current version:** v1 — Idempotent Core
**Planned:** Resilience4j, Kafka events, observability stack (see [Roadmap](#roadmap))

## Design decisions

| Decision | Rationale |
|---|---|
| Client-supplied `Idempotency-Key` header | Follows Stripe's battle-tested pattern. Decouples retry logic from the server; clients control the retry boundary. |
| `ConcurrentHashMap.computeIfAbsent` as the idempotency store | Atomic check-then-act without explicit locking. Thread-safe for single-instance deployments. In a multi-instance setup, this is replaced by a distributed store (DynamoDB `attribute_not_exists` or Redis `SETNX`). |
| `code` field separated from `message` in error responses | `code` is a stable machine-readable contract for clients to program against. `message` is human-readable and can change without breaking clients. |
| `retryable` boolean in all error responses | Eliminates guesswork on the client: `false` means don't retry (contract violation), `true` means retry with backoff (transient failure). |
| `X-Correlation-Id` propagated through MDC | Every log line carries the trace ID without polluting business code. Enables log correlation without a full APM agent. |

## Tech stack

- **Java 21** · **Spring Boot 3.3** · Maven
- Spring Web · Spring Validation · Spring Actuator

## Running locally

```bash
./mvnw spring-boot:run
```

Service starts at `http://localhost:8080`
Health: `GET /actuator/health`

## API reference

### `POST /payments`

Creates a payment. Idempotent per `Idempotency-Key`.

**Headers**

| Header | Required | Description |
|---|---|---|
| `Content-Type` | yes | `application/json` |
| `Idempotency-Key` | yes | Client-generated unique key (UUID recommended) |

**Request body**

```json
{
  "amount": 100.50,
  "currency": "BRL",
  "to": "acc-123"
}
```

**Responses**

| Status | Code | Scenario |
|---|---|---|
| `201 Created` | — | Payment created |
| `200 OK` | — | Duplicate request — same result returned, no side effect |
| `422 Unprocessable Entity` | `idempotency_conflict` | Same key, different payload |
| `400 Bad Request` | `validation_error` | Invalid request body |

**Error shape**

```json
{
  "code": "idempotency_conflict",
  "message": "Idempotency key reused with a different payload",
  "traceId": "c3b4a1d2e3f4...",
  "retryable": false
}
```

**Examples**

```bash
# First call → 201 Created
curl -i -X POST http://localhost:8080/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
  -d '{"amount": 100.50, "currency": "BRL", "to": "acc-123"}'

# Same key + same body → 200 OK (idempotent replay, no duplicate charge)
curl -i -X POST http://localhost:8080/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
  -d '{"amount": 100.50, "currency": "BRL", "to": "acc-123"}'

# Same key + different body → 422 idempotency_conflict
curl -i -X POST http://localhost:8080/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 550e8400-e29b-41d4-a716-446655440000" \
  -d '{"amount": 999.00, "currency": "USD", "to": "acc-999"}'
```

## Running tests

```bash
./mvnw test
```

4 integration tests cover the full API contract — one test per response type.

## Roadmap

- [x] **v1** — Idempotent payment creation
- [ ] **v2** — Resilience: Resilience4j retry + exponential backoff, circuit breaker, bulkhead, timeout
- [ ] **v3** — Event-driven: Kafka producer/consumer, retry topic, dead letter queue
- [ ] **v4** — Observability: Micrometer metrics, Prometheus scrape endpoint, correlation-id tracing
