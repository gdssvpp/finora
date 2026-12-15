package com.finora.household;

import com.finora.identity.UserPlan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "plan_catalog")
public class PlanCatalog {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "code", nullable = false, length = 16)
    private UserPlan code;

    @Column(name = "max_owned_households", nullable = false)
    private int maxOwnedHouseholds;

    @Column(name = "max_joined_households", nullable = false)
    private int maxJoinedHouseholds;

    @Column(name = "max_total_households", nullable = false)
    private int maxTotalHouseholds;

    protected PlanCatalog() {}

    public UserPlan getCode() {
        return code;
    }

    public int getMaxOwnedHouseholds() {
        return maxOwnedHouseholds;
    }

    public int getMaxJoinedHouseholds() {
        return maxJoinedHouseholds;
    }

    public int getMaxTotalHouseholds() {
        return maxTotalHouseholds;
    }
}