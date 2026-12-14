package com.finora.shared.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "audit_event")
@Immutable
@EntityListeners(AuditEventImmutabilityListener.class)
public class AuditEvent {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "action", nullable = false, length = 128)
    private String action;

    @Column(name = "subject_type", nullable = false, length = 128)
    private String subjectType;

    @Column(name = "actor_snapshot", nullable = false, length = 2048)
    private String actorSnapshotJson;

    @Column(name = "household_snapshot", length = 2048)
    private String householdSnapshotJson;

    @Column(name = "subject_snapshot", nullable = false, length = 2048)
    private String subjectSnapshotJson;

    @Column(name = "detail_snapshot", length = 4096)
    private String detailSnapshot;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "correlation_id", length = 64)
    private String correlationId;

    protected AuditEvent() {}

    static AuditEvent create(
            String action,
            String subjectType,
            String actorSnapshotJson,
            String householdSnapshotJson,
            String subjectSnapshotJson,
            String detailSnapshot,
            Instant occurredAt,
            String correlationId) {
        AuditEvent event = new AuditEvent();
        event.id = UUID.randomUUID();
        event.action = action;
        event.subjectType = subjectType;
        event.actorSnapshotJson = actorSnapshotJson;
        event.householdSnapshotJson = householdSnapshotJson;
        event.subjectSnapshotJson = subjectSnapshotJson;
        event.detailSnapshot = detailSnapshot;
        event.occurredAt = occurredAt;
        event.correlationId = correlationId;
        return event;
    }

    public UUID getId() {
        return id;
    }

    public String getAction() {
        return action;
    }

    public String getSubjectType() {
        return subjectType;
    }

    public String getActorSnapshotJson() {
        return actorSnapshotJson;
    }

    public String getHouseholdSnapshotJson() {
        return householdSnapshotJson;
    }

    public String getSubjectSnapshotJson() {
        return subjectSnapshotJson;
    }

    public String getDetailSnapshot() {
        return detailSnapshot;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getCorrelationId() {
        return correlationId;
    }
}