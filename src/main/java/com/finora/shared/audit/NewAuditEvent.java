package com.finora.shared.audit;

import java.util.Optional;

public record NewAuditEvent(
        String action,
        String subjectType,
        IdentitySnapshot actorSnapshot,
        IdentitySnapshot subjectSnapshot,
        Optional<IdentitySnapshot> householdSnapshot,
        boolean householdScoped,
        Optional<String> detailSnapshot) {

    public NewAuditEvent {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("action is required");
        }
        if (subjectType == null || subjectType.isBlank()) {
            throw new IllegalArgumentException("subjectType is required");
        }
    }
}