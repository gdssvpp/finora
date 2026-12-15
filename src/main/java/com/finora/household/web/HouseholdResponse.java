package com.finora.household.web;

import com.finora.household.HouseholdRole;
import com.finora.household.HouseholdStatus;
import java.time.Instant;
import java.util.UUID;

public record HouseholdResponse(
        UUID id,
        String name,
        HouseholdStatus status,
        HouseholdRole role,
        Instant createdAt,
        Instant updatedAt) {}