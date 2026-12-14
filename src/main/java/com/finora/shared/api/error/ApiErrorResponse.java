package com.finora.shared.api.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiErrorResponse(
        ErrorCode code, String message, String correlationId, List<FieldViolation> fields) {

    public static ApiErrorResponse of(ErrorCode code, String message, String correlationId) {
        return new ApiErrorResponse(code, message, correlationId, List.of());
    }

    public static ApiErrorResponse withFields(
            ErrorCode code, String message, String correlationId, List<FieldViolation> fields) {
        return new ApiErrorResponse(code, message, correlationId, fields);
    }
}