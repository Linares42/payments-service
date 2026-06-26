package dev.matheus.payments;

/** Mesma Idempotency-Key usada com um corpo diferente → 422. */
public class IdempotencyConflictException extends RuntimeException {
    public IdempotencyConflictException(String key) {
        super("Idempotency-Key '" + key + "' já foi usada com um corpo diferente");
    }
}

