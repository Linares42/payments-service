package dev.matheus.payments;

import java.util.List;

/**
 * Modelo de erro ÚNICO da API. Todo erro sai assim.
 *  - code:      string estável p/ o cliente programar contra (não a message)
 *  - message:   legível p/ humano
 *  - traceId:   correlation-id → liga erro ao log
 *  - retryable: o cliente pode tentar de novo? (5xx transitório=true, 4xx contrato=false)
 *  - fields:    detalhes de validação (opcional)
 */
public record ApiError(
        String code,
        String message,
        String traceId,
        boolean retryable,
        List<FieldError> fields
) {
    public record FieldError(String field, String message) {}

    public static ApiError of(String code, String message, boolean retryable) {
        return new ApiError(code, message, MDCKeys.traceId(), retryable, null);
    }

    public static ApiError of(String code, String message, boolean retryable, List<FieldError> fields) {
        return new ApiError(code, message, MDCKeys.traceId(), retryable, fields);
    }
}

