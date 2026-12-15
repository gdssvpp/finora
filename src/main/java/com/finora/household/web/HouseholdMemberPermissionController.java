package com.finora.household.web;

import com.finora.household.HouseholdPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/households", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Household permissions")
public class HouseholdMemberPermissionController {

    private final HouseholdPermissionService householdPermissionService;

    public HouseholdMemberPermissionController(HouseholdPermissionService householdPermissionService) {
        this.householdPermissionService = householdPermissionService;
    }

    @PutMapping(path = "/{householdId}/members/{memberUserId}/permissions", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Grant or revoke a changeable member capability")
    public void updatePermission(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID householdId,
            @PathVariable UUID memberUserId,
            @Valid @RequestBody UpdateMemberPermissionRequest request) {
        householdPermissionService.setMemberPermission(
                userId(jwt), householdId, memberUserId, request.permission(), request.granted());
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}