package com.finora.household;

import com.finora.identity.UserAccount;
import com.finora.shared.audit.IdentitySnapshot;
import java.util.UUID;

public final class HouseholdAuditSupport {

    private HouseholdAuditSupport() {}

    public static IdentitySnapshot actor(UserAccount user) {
        return new IdentitySnapshot(user.getId().toString(), user.getName());
    }

    public static IdentitySnapshot household(Household household) {
        return new IdentitySnapshot(household.getId().toString(), household.getName());
    }

    public static IdentitySnapshot subjectUser(UUID userId, String label) {
        return new IdentitySnapshot(userId.toString(), label);
    }
}