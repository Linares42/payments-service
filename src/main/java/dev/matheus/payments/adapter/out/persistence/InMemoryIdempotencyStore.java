package dev.matheus.payments.adapter.out.persistence;

import dev.matheus.payments.application.port.out.IdempotencyPort;
import dev.matheus.payments.domain.Payment;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Component
public class InMemoryIdempotencyStore implements IdempotencyPort {

    private final Map<String, Record> store = new ConcurrentHashMap<>();

    @Override
    public Result saveIfAbsent(String key, String requestHash, Supplier<Payment> creator) {
        boolean[] created = {false};
        
        Record record = store.computeIfAbsent(key, k -> {
            created[0] = true;
            return new Record(requestHash, creator.get());
        });
        return new Result(record, created[0]);
    }
}
