package com.finora.household.web;

import com.finora.household.HouseholdAuditQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/households", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Households")
public class HouseholdAuditController {

    private final HouseholdAuditQueryService householdAuditQueryService;

    public HouseholdAuditController(HouseholdAuditQueryService householdAuditQueryService) {
        this.householdAuditQueryService = householdAuditQueryService;
    }

    @GetMapping("/{householdId}/audit-events")
    @Operation(summary = "List audit events for a household")
    public List<HouseholdAuditEventResponse> list(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        return householdAuditQueryService
                .listForHousehold(UUID.fromString(jwt.getSubject()), householdId)
                .stream()
                .map(HouseholdAuditController::toResponse)
                .toList();
    }

    private static HouseholdAuditEventResponse toResponse(HouseholdAuditQueryService.HouseholdAuditEventView view) {
        return new HouseholdAuditEventResponse(
                view.id(),
                view.action(),
                view.subjectType(),
                view.actorId(),
                view.actorLabel(),
                view.subjectId(),
                view.subjectLabel(),
                view.occurredAt(),
                view.detailSnapshot());
    }
}