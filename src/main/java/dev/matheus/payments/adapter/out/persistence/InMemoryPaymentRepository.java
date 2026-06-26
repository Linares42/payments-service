package dev.matheus.payments.adapter.out.persistence;

import dev.matheus.payments.application.port.out.PaymentRepositoryPort;
import dev.matheus.payments.domain.Payment;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryPaymentRepository implements PaymentRepositoryPort {

    private final Map<String, Payment> store = new ConcurrentHashMap<>();

    @Override
    public void save(Payment payment) {
        store.put(payment.id(), payment);
    }

    @Override
    public Optional<Payment> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }
}
