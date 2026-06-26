package dev.matheus.payments.application.port.out;

import dev.matheus.payments.domain.Payment;

import java.util.function.Supplier;

public interface IdempotencyPort {
    record Record(String requestHash, Payment payment) {}
    record Result(Record record, boolean created) {}

    Result saveIfAbsent(String key, String requestHash, Supplier<Payment> creator);
}
