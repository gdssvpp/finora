package com.finora.card.web;

import com.finora.card.CardRegistrationRules;
import com.finora.card.HouseholdCard;
import com.finora.card.HouseholdCardService;
import com.finora.shared.money.Money;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/households/{householdId}/cards", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Household cards")
public class HouseholdCardController {

    private final HouseholdCardService householdCardService;

    public HouseholdCardController(HouseholdCardService householdCardService) {
        this.householdCardService = householdCardService;
    }

    @GetMapping
    @Operation(summary = "List household-owned cards")
    public List<HouseholdCardResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId) {
        return householdCardService.listForMember(userId(jwt), householdId).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{cardId}")
    @Operation(summary = "Get one household-owned card")
    public HouseholdCardResponse get(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId, @PathVariable UUID cardId) {
        return toResponse(householdCardService.getForMember(userId(jwt), householdId, cardId));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a household-owned card")
    public HouseholdCardResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID householdId,
            @Valid @RequestBody UpsertPersonalCardRequest request) {
        return toResponse(householdCardService.create(userId(jwt), householdId, toCommand(request)));
    }

    @PutMapping(path = "/{cardId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update a household-owned card")
    public HouseholdCardResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID householdId,
            @PathVariable UUID cardId,
            @Valid @RequestBody UpsertPersonalCardRequest request) {
        return toResponse(householdCardService.update(userId(jwt), householdId, cardId, toCommand(request)));
    }

    @DeleteMapping("/{cardId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a household-owned card (lifecycle stop)")
    public void delete(
            @AuthenticationPrincipal Jwt jwt, @PathVariable UUID householdId, @PathVariable UUID cardId) {
        householdCardService.delete(userId(jwt), householdId, cardId);
    }

    private HouseholdCardResponse toResponse(HouseholdCard card) {
        Money limit = card.getCreditLimit();
        return new HouseholdCardResponse(
                card.getId(),
                card.getName(),
                card.getCardType(),
                card.getLastFourDigits(),
                card.getExpirationDate(),
                card.getClosingDay(),
                card.getDueDay(),
                limit == null ? null : limit.amount().toPlainString(),
                card.getStatus(),
                householdCardService.isExpired(card),
                card.getCreatedAt(),
                card.getUpdatedAt());
    }

    private static CardRegistrationRules.CardCommand toCommand(UpsertPersonalCardRequest request) {
        Money limit = request.creditLimit() == null ? null : Money.of(request.creditLimit());
        return new CardRegistrationRules.CardCommand(
                request.name(),
                request.type(),
                request.lastFourDigits(),
                request.expirationDate(),
                request.closingDay(),
                request.dueDay(),
                limit);
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}