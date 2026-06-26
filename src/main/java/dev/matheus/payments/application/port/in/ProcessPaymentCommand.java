package dev.matheus.payments.application.port.in;

import java.math.BigDecimal;

public record ProcessPaymentCommand(BigDecimal amount, String currency, String to) {}
