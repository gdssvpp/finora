package com.finora.shared.audit;

public class AuditEventMutationForbiddenException extends RuntimeException {

    public AuditEventMutationForbiddenException() {
        super("Audit events are immutable");
    }
}