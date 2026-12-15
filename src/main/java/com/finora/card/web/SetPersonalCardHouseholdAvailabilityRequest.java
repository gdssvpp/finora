package com.finora.card.web;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SetPersonalCardHouseholdAvailabilityRequest(
        @NotNull UUID householdId, @NotNull Boolean available) {}