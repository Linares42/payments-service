package dev.matheus.payments;

import java.math.BigDecimal;
import java.time.Instant;

/** Recurso criado. Imutável (record) — sem setters, sem estado escondido. */
public record Payment(
        String id,
        BigDecimal amount,
        String currency,
        String to,
        String status,
        Instant createdAt
) {
}

