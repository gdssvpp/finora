package com.finora.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "utc_instant_probe")
class UtcInstantProbeEntity {

    @Id
    private Long id;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected UtcInstantProbeEntity() {
    }

    UtcInstantProbeEntity(Long id, Instant occurredAt) {
        this.id = id;
        this.occurredAt = occurredAt;
    }

    Instant getOccurredAt() {
        return occurredAt;
    }
}
