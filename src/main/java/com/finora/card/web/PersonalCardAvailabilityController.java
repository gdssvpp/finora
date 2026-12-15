package com.finora.card.web;

import com.finora.card.PersonalCardAvailabilityService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Personal card availability")
public class PersonalCardAvailabilityController {

    private final PersonalCardAvailabilityService personalCardAvailabilityService;

    public PersonalCardAvailabilityController(PersonalCardAvailabilityService personalCardAvailabilityService) {
        this.personalCardAvailabilityService = personalCardAvailabilityService;
    }

    @PutMapping(
            path = "/api/v1/users/me/cards/{cardId}/household-availability",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Mark a personal card available or unavailable in a household")
    public void setAvailability(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID cardId,
            @Valid @RequestBody SetPersonalCardHouseholdAvailabilityRequest request) {
        personalCardAvailabilityService.setAvailability(
                userId(jwt), cardId, request.householdId(), request.available());
    }

    @GetMapping(
            path = "/api/v1/households/{householdId}/available-personal-cards",
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "List personal cards made available in a household")
    public List<AvailablePersonalCardResponse> listAvailable(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        return personalCardAvailabilityService.listAvailableInHousehold(userId(jwt), householdId).stream()
                .map(view -> new AvailablePersonalCardResponse(
                        view.id(),
                        view.ownerUserId(),
                        view.name(),
                        view.type(),
                        view.lastFourDigits(),
                        view.expirationDate(),
                        view.expired()))
                .toList();
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}