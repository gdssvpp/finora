package com.finora.household;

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
@Table(name = "household_membership")
public class HouseholdMembership {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @Column(name = "user_id", nullable = false, length = 36)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 16)
    private HouseholdRole role;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    protected HouseholdMembership() {}

    static HouseholdMembership createOwner(Household household, UUID userId, Instant joinedAt) {
        HouseholdMembership membership = new HouseholdMembership();
        membership.id = UUID.randomUUID();
        membership.household = household;
        membership.userId = userId;
        membership.role = HouseholdRole.OWNER;
        membership.joinedAt = joinedAt;
        return membership;
    }

    static HouseholdMembership createMember(Household household, UUID userId, Instant joinedAt) {
        HouseholdMembership membership = new HouseholdMembership();
        membership.id = UUID.randomUUID();
        membership.household = household;
        membership.userId = userId;
        membership.role = HouseholdRole.MEMBER;
        membership.joinedAt = joinedAt;
        return membership;
    }

    public UUID getId() {
        return id;
    }

    public Household getHousehold() {
        return household;
    }

    public UUID getUserId() {
        return userId;
    }

    public HouseholdRole getRole() {
        return role;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    void demoteToMember() {
        this.role = HouseholdRole.MEMBER;
    }

    void promoteToOwner() {
        this.role = HouseholdRole.OWNER;
    }
}