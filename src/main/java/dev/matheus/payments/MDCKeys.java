package dev.matheus.payments;

import org.slf4j.MDC;

/** Acesso ao correlation-id corrente (preenchido pelo CorrelationIdFilter). */
public final class MDCKeys {
    public static final String TRACE_ID = "traceId";

    private MDCKeys() {}

    public static String traceId() {
        String v = MDC.get(TRACE_ID);
        return v == null ? "-" : v;
    }
}

