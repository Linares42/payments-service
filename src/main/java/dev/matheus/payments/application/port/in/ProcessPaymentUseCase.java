package dev.matheus.payments.application.port.in;

import dev.matheus.payments.domain.Payment;

public interface ProcessPaymentUseCase {
    CreateResult process(String idempotencyKey, ProcessPaymentCommand command);

    record CreateResult(Payment payment, boolean created) {}
}
