package dev.matheus.payments;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Store de idempotência.
 *
 * ⚠ Trade-off do lab (anotado no design.md):
 *   ConcurrentHashMap = em memória, por instância. NÃO sobrevive a restart
 *   nem a múltiplas tasks no ECS. Em produção isso seria:
 *     - DynamoDB com ConditionExpression attribute_not_exists(pk)  (atômico, distribuído, TTL)
 *     - ou Redis SETNX + TTL.
 *   A interface aqui (saveIfAbsent atômico) é justamente a mesma ideia.
 */
@Component
public class IdempotencyStore {

    public record Record(String requestHash, Payment payment) {}

    private final Map<String, Record> store = new ConcurrentHashMap<>();

    /**
     * Operação atômica: se a chave não existe, cria via supplier e marca created=true.
     * Se já existe, devolve o registro salvo. computeIfAbsent garante uma única criação
     * mesmo sob concorrência (duas requests simultâneas com a mesma chave).
     */
    public Result saveIfAbsent(String key, String requestHash, Supplier<Payment> creator) {
        boolean[] created = {false};
        Record record = store.computeIfAbsent(key, k -> {
            created[0] = true;
            return new Record(requestHash, creator.get());
        });
        return new Result(record, created[0]);
    }

    public record Result(Record record, boolean created) {}
}

