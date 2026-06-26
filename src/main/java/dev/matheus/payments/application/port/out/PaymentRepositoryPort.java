package dev.matheus.payments.application.port.out;

import dev.matheus.payments.domain.Payment;

import java.util.Optional;

public interface PaymentRepositoryPort {
    void save(Payment payment);
    Optional<Payment> findById(String id);
}
