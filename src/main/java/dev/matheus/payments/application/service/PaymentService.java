package dev.matheus.payments.application.service;

import dev.matheus.payments.application.port.in.FindPaymentUseCase;
import dev.matheus.payments.application.port.in.ProcessPaymentCommand;
import dev.matheus.payments.application.port.in.ProcessPaymentUseCase;
import dev.matheus.payments.application.port.out.IdempotencyPort;
import dev.matheus.payments.application.port.out.PaymentRepositoryPort;
import dev.matheus.payments.domain.Payment;
import dev.matheus.payments.domain.exception.IdempotencyConflictException;
import dev.matheus.payments.domain.exception.PaymentNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Service
public class PaymentService implements ProcessPaymentUseCase, FindPaymentUseCase {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final IdempotencyPort idempotency;
    private final PaymentRepositoryPort repository;

    public PaymentService(IdempotencyPort idempotency, PaymentRepositoryPort repository) {
        this.idempotency = idempotency;
        this.repository = repository;
    }

    @Override
    public CreateResult process(String idempotencyKey, ProcessPaymentCommand command) {
        String hash = hashOf(command);

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            Payment payment = build(command);
            repository.save(payment);
            log.warn("payment.created_without_idempotency_key paymentId={}", payment.id());
            return new CreateResult(payment, true);
        }

        IdempotencyPort.Result result = idempotency.saveIfAbsent(idempotencyKey, hash, () -> build(command));
        IdempotencyPort.Record record = result.record();

        if (!result.created()) {
            if (!Objects.equals(record.requestHash(), hash)) {
                log.warn("payment.idempotency_conflict key={}", idempotencyKey);
                throw new IdempotencyConflictException(idempotencyKey);
            }
            log.info("payment.replayed key={} paymentId={}", idempotencyKey, record.payment().id());
            return new CreateResult(record.payment(), false);
        }

        repository.save(record.payment());
        log.info("payment.created key={} paymentId={}", idempotencyKey, record.payment().id());
        return new CreateResult(record.payment(), true);
    }

    @Override
    public Payment findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));
    }

    private Payment build(ProcessPaymentCommand command) {
        return new Payment(
                UUID.randomUUID().toString(),
                command.amount(),
                command.currency(),
                command.to(),
                "CONFIRMED",
                Instant.now()
        );
    }

    private String hashOf(ProcessPaymentCommand command) {
        return Integer.toHexString(Objects.hash(
                command.amount() == null ? null : command.amount().stripTrailingZeros(),
                command.currency(),
                command.to()
        ));
    }
}
