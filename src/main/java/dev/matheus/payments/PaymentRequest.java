package dev.matheus.payments;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Payload de entrada. Bean Validation roda ANTES do controller,
 * então amount<=0 ou currency vazio nunca chegam na regra de negócio.
 */
public record PaymentRequest(
        @NotNull(message = "amount é obrigatório")
        @Positive(message = "amount deve ser maior que zero")
        BigDecimal amount,

        @NotBlank(message = "currency é obrigatório")
        String currency,

        @NotBlank(message = "to é obrigatório")
        String to
) {
}

