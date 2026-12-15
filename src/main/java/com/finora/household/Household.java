package com.finora.household;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "household")
public class Household {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private HouseholdStatus status;

    @Column(name = "created_by", nullable = false, length = 36)
    private UUID createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    protected Household() {}

    static Household createActive(UUID createdBy, String name, Instant now) {
        Household household = new Household();
        household.id = UUID.randomUUID();
        household.name = name;
        household.status = HouseholdStatus.ACTIVE;
        household.createdBy = createdBy;
        household.createdAt = now;
        household.updatedAt = now;
        return household;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public HouseholdStatus getStatus() {
        return status;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getArchivedAt() {
        return archivedAt;
    }

    void rename(String name, Instant now) {
        this.name = name;
        this.updatedAt = now;
    }

    void archive(Instant now) {
        if (status == HouseholdStatus.ARCHIVED) {
            throw new HouseholdAlreadyArchivedException();
        }
        if (status != HouseholdStatus.ACTIVE) {
            throw new IllegalStateException("Only active households can be archived");
        }
        status = HouseholdStatus.ARCHIVED;
        archivedAt = now;
        updatedAt = now;
    }

    void reactivate(Instant now) {
        if (status != HouseholdStatus.ARCHIVED) {
            throw new IllegalStateException("Only archived households can be reactivated");
        }
        if (!HouseholdArchivePolicy.isWithinRecoveryWindow(this, now)) {
            throw new HouseholdRecoveryWindowEndedException();
        }
        status = HouseholdStatus.ACTIVE;
        updatedAt = now;
    }

    public static void assertActiveForMutation(Household household) {
        if (household.getStatus() != HouseholdStatus.ACTIVE) {
            throw new HouseholdArchivedException();
        }
    }
}