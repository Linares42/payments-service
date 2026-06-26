package dev.matheus.payments.adapter.in.web;

import org.slf4j.MDC;

final class MDCKeys {
    static final String TRACE_ID = "traceId";

    private MDCKeys() {}

    static String traceId() {
        String v = MDC.get(TRACE_ID);
        return v == null ? "-" : v;
    }
}
