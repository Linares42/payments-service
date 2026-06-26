package dev.matheus.payments.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Payment(
        String id,
        BigDecimal amount,
        String currency,
        String to,
        String status,
        Instant createdAt
) {}
