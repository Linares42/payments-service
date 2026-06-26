package dev.matheus.payments;

public class PaymentNotFoundException extends RuntimeException {
    public PaymentNotFoundException(String id) {
        super("Pagamento não encontrado: " + id);
    }
}

