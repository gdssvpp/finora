package com.finora.category;

import com.finora.household.Household;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "household_category")
public class HouseholdCategory {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "name_normalized", nullable = false, length = 128)
    private String nameNormalized;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private HouseholdCategoryStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected HouseholdCategory() {}

    static HouseholdCategory createActive(Household household, String displayName, String normalizedName, Instant now) {
        HouseholdCategory category = new HouseholdCategory();
        category.id = UUID.randomUUID();
        category.household = household;
        category.name = displayName;
        category.nameNormalized = normalizedName;
        category.status = HouseholdCategoryStatus.ACTIVE;
        category.createdAt = now;
        category.updatedAt = now;
        return category;
    }

    public UUID getId() {
        return id;
    }

    public Household getHousehold() {
        return household;
    }

    public String getName() {
        return name;
    }

    public String getNameNormalized() {
        return nameNormalized;
    }

    public HouseholdCategoryStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    void rename(String displayName, String normalizedName, Instant now) {
        this.name = displayName;
        this.nameNormalized = normalizedName;
        this.updatedAt = now;
    }

    void softDelete(Instant now) {
        this.status = HouseholdCategoryStatus.SOFT_DELETED;
        this.nameNormalized = "deleted:" + id;
        this.updatedAt = now;
    }
}