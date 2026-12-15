package com.finora.household.web;

import com.finora.household.HouseholdLeaveService;
import com.finora.household.HouseholdLifecycleService;
import com.finora.household.HouseholdOwnershipService;
import com.finora.household.HouseholdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/households", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Households")
public class HouseholdController {

    private final HouseholdService householdService;
    private final HouseholdOwnershipService householdOwnershipService;
    private final HouseholdLifecycleService householdLifecycleService;
    private final HouseholdLeaveService householdLeaveService;

    public HouseholdController(
            HouseholdService householdService,
            HouseholdOwnershipService householdOwnershipService,
            HouseholdLifecycleService householdLifecycleService,
            HouseholdLeaveService householdLeaveService) {
        this.householdService = householdService;
        this.householdOwnershipService = householdOwnershipService;
        this.householdLifecycleService = householdLifecycleService;
        this.householdLeaveService = householdLeaveService;
    }

    @GetMapping
    @Operation(summary = "List active households for the current user")
    public List<HouseholdResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return householdService.listForUser(userId(jwt)).stream()
                .map(HouseholdController::toResponse)
                .toList();
    }

    @GetMapping("/{householdId}")
    @Operation(summary = "Get one household the user belongs to")
    public HouseholdResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        return toResponse(householdService.getForUser(userId(jwt), householdId));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a household")
    public HouseholdResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateHouseholdRequest request) {
        return toResponse(householdService.create(userId(jwt), request.name()));
    }

    @PostMapping(path = "/{householdId}/transfer-ownership", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Transfer household ownership to a member")
    public void transferOwnership(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID householdId,
            @Valid @RequestBody TransferOwnershipRequest request) {
        householdOwnershipService.transferOwnership(userId(jwt), householdId, request.targetUserId());
    }

    @PostMapping(path = "/{householdId}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Archive a household (owner only)")
    public void archive(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        householdLifecycleService.archive(userId(jwt), householdId);
    }

    @PostMapping(path = "/{householdId}/reactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reactivate an archived household (owner only)")
    public void reactivate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        householdLifecycleService.reactivate(userId(jwt), householdId);
    }

    @PostMapping(path = "/{householdId}/leave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Leave a household")
    public void leave(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        householdLeaveService.leave(userId(jwt), householdId);
    }

    @PatchMapping(path = "/{householdId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Rename a household (owner only)")
    public HouseholdResponse rename(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID householdId,
            @Valid @RequestBody RenameHouseholdRequest request) {
        return toResponse(householdService.rename(userId(jwt), householdId, request.name()));
    }

    private static HouseholdResponse toResponse(HouseholdService.HouseholdView view) {
        return new HouseholdResponse(
                view.id(), view.name(), view.status(), view.role(), view.createdAt(), view.updatedAt());
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}