package dev.matheus.payments;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final IdempotencyStore idempotency;
    private final Map<String, Payment> payments = new ConcurrentHashMap<>();

    public PaymentService(IdempotencyStore idempotency) {
        this.idempotency = idempotency;
    }

    /**
     * Cria um pagamento de forma idempotente.
     *
     * @return CreateResult com o pagamento e se foi criado agora (201) ou é replay (200)
     * @throws IdempotencyConflictException se a chave já existir com corpo diferente
     */
    public CreateResult create(String idempotencyKey, PaymentRequest request) {
        String hash = hashOf(request);

        // Sem chave: cria sem garantia (escolha consciente — ver README).
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            Payment p = build(request);
            payments.put(p.id(), p);
            log.warn("payment.created without idempotency-key paymentId={} traceId={}", p.id(), MDCKeys.traceId());
            return new CreateResult(p, true);
        }

        IdempotencyStore.Result result =
                idempotency.saveIfAbsent(idempotencyKey, hash, () -> build(request));

        IdempotencyStore.Record record = result.record();

        if (!result.created()) {
            if (!Objects.equals(record.requestHash(), hash)) {
                log.warn("payment.idempotency_conflict key={} traceId={}", idempotencyKey, MDCKeys.traceId());
                throw new IdempotencyConflictException(idempotencyKey);
            }
            log.info("payment.replayed key={} paymentId={} traceId={}",
                    idempotencyKey, record.payment().id(), MDCKeys.traceId());
            return new CreateResult(record.payment(), false);
        }

        payments.put(record.payment().id(), record.payment());
        log.info("payment.created key={} paymentId={} traceId={}",
                idempotencyKey, record.payment().id(), MDCKeys.traceId());
        return new CreateResult(record.payment(), true);
    }

    public Payment find(String id) {
        Payment p = payments.get(id);
        if (p == null) {
            throw new PaymentNotFoundException(id);
        }
        return p;
    }

    private Payment build(PaymentRequest req) {
        return new Payment(
                UUID.randomUUID().toString(),
                req.amount(),
                req.currency(),
                req.to(),
                "CONFIRMED",
                Instant.now()
        );
    }

    /** Hash estável do conteúdo da request — define "mesmo corpo". */
    private String hashOf(PaymentRequest req) {
        return Integer.toHexString(Objects.hash(
                req.amount() == null ? null : req.amount().stripTrailingZeros(),
                req.currency(),
                req.to()
        ));
    }

    public record CreateResult(Payment payment, boolean created) {}
}

