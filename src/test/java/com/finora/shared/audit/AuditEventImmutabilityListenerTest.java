package com.finora.shared.audit;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class AuditEventImmutabilityListenerTest {

    @Test
    void listenerRejectsUpdateAndRemoveLifecycle() {
        AuditEventImmutabilityListener listener = new AuditEventImmutabilityListener();
        AuditEvent event =
                AuditEvent.create("ACTION", "SUBJECT", "{}", null, "{}", null, Instant.parse("2026-01-01T00:00:00Z"), null);

        assertThrows(AuditEventMutationForbiddenException.class, () -> listener.rejectMutation(event));
    }
}