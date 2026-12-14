package com.finora.shared.audit;

import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;

public class AuditEventImmutabilityListener {

    @PreUpdate
    @PreRemove
    void rejectMutation(AuditEvent event) {
        throw new AuditEventMutationForbiddenException();
    }
}