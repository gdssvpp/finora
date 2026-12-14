package com.finora.shared.api.correlation;

import java.util.UUID;
import java.util.regex.Pattern;

public final class CorrelationId {

    public static final String HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";

    private static final Pattern SAFE_CLIENT_VALUE = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    private CorrelationId() {}

    /**
     * Uses a client value only when it is a short safe token; otherwise generates a new id.
     */
    public static String resolve(String headerValue) {
        if (headerValue != null) {
            String trimmed = headerValue.trim();
            if (!trimmed.isEmpty() && SAFE_CLIENT_VALUE.matcher(trimmed).matches()) {
                return trimmed;
            }
        }
        return UUID.randomUUID().toString();
    }
}