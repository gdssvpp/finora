package com.finora.household.web;

import java.time.Instant;
import java.util.UUID;

public record HouseholdAuditEventResponse(
        UUID id,
        String action,
        String subjectType,
        String actorId,
        String actorLabel,
        String subjectId,
        String subjectLabel,
        Instant occurredAt,
        String detailSnapshot) {}