package dev.matheus.payments.domain.exception;

public class IdempotencyConflictException extends RuntimeException {
    public IdempotencyConflictException(String key) {
        super("Idempotency-Key '" + key + "' already used with a different payload");
    }
}
