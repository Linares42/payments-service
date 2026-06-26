package dev.matheus.payments.adapter.in.web;

import dev.matheus.payments.application.port.in.FindPaymentUseCase;
import dev.matheus.payments.application.port.in.ProcessPaymentCommand;
import dev.matheus.payments.application.port.in.ProcessPaymentUseCase;
import dev.matheus.payments.domain.Payment;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final ProcessPaymentUseCase processPayment;
    private final FindPaymentUseCase findPayment;

    public PaymentController(ProcessPaymentUseCase processPayment, FindPaymentUseCase findPayment) {
        this.processPayment = processPayment;
        this.findPayment = findPayment;
    }

    @PostMapping
    public ResponseEntity<Payment> create(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PaymentRequest request) {

        var command = new ProcessPaymentCommand(request.amount(), request.currency(), request.to());
        var result = processPayment.process(idempotencyKey, command);

        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.payment());
    }

    @GetMapping("/{id}")
    public Payment get(@PathVariable String id) {
        return findPayment.findById(id);
    }
}
