package com.finora.household.web;

import com.finora.household.HouseholdInvitationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Household invitations")
public class HouseholdInvitationController {

    private final HouseholdInvitationService householdInvitationService;

    public HouseholdInvitationController(HouseholdInvitationService householdInvitationService) {
        this.householdInvitationService = householdInvitationService;
    }

    @PostMapping(
            path = "/api/v1/households/{householdId}/invitations",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Generate a household invitation code")
    public InvitationCodeResponse generate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        String code = householdInvitationService.generateCode(userId(jwt), householdId);
        return new InvitationCodeResponse(code);
    }

    @PostMapping(path = "/api/v1/households/{householdId}/invitations/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancel the active household invitation code")
    public void cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        householdInvitationService.cancel(userId(jwt), householdId);
    }

    @PostMapping(
            path = "/api/v1/household-invitations/redeem",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Redeem an invitation code")
    public void redeem(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RedeemInvitationRequest request) {
        householdInvitationService.redeem(userId(jwt), request.code());
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}