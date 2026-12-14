package com.finora.household;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public final class HouseholdArchivePolicy {

    static final long RECOVERY_WINDOW_HOURS = 15L * 24L;

    private HouseholdArchivePolicy() {}

    public static boolean isWithinRecoveryWindow(Household household, Instant now) {
        if (household.getStatus() != HouseholdStatus.ARCHIVED || household.getArchivedAt() == null) {
            return false;
        }
        Instant windowEnd = household.getArchivedAt().plus(RECOVERY_WINDOW_HOURS, ChronoUnit.HOURS);
        return !now.isAfter(windowEnd);
    }

    public static boolean isViewableByMember(Household household, Instant now) {
        if (household.getStatus() == HouseholdStatus.ACTIVE) {
            return true;
        }
        return isWithinRecoveryWindow(household, now);
    }

    public static Instant archiveListCutoff(Instant now) {
        return now.minus(RECOVERY_WINDOW_HOURS, ChronoUnit.HOURS);
    }
}