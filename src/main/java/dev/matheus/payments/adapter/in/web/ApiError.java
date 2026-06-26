package dev.matheus.payments.adapter.in.web;

import java.util.List;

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
