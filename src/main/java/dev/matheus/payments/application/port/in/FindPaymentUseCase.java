package dev.matheus.payments.application.port.in;

import dev.matheus.payments.domain.Payment;

public interface FindPaymentUseCase {
    Payment findById(String id);
}
