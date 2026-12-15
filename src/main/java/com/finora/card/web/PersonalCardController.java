package com.finora.card.web;

import com.finora.card.PersonalCard;
import com.finora.card.PersonalCardService;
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
@RequestMapping(path = "/api/v1/users/me/cards", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Personal cards")
public class PersonalCardController {

    private final PersonalCardService personalCardService;

    public PersonalCardController(PersonalCardService personalCardService) {
        this.personalCardService = personalCardService;
    }

    @GetMapping
    @Operation(summary = "List personal cards for the current user")
    public List<PersonalCardResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return personalCardService.listForOwner(userId(jwt)).stream()
                .map(card -> toResponse(card))
                .toList();
    }

    @GetMapping("/{cardId}")
    @Operation(summary = "Get one personal card")
    public PersonalCardResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID cardId) {
        return toResponse(personalCardService.getForOwner(userId(jwt), cardId));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a personal card")
    public PersonalCardResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpsertPersonalCardRequest request) {
        PersonalCard card = personalCardService.create(userId(jwt), toCommand(request));
        return toResponse(card);
    }

    @PutMapping(path = "/{cardId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update a personal card")
    public PersonalCardResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID cardId,
            @Valid @RequestBody UpsertPersonalCardRequest request) {
        PersonalCard card = personalCardService.update(userId(jwt), cardId, toCommand(request));
        return toResponse(card);
    }

    @DeleteMapping("/{cardId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a personal card (lifecycle stop)")
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID cardId) {
        personalCardService.delete(userId(jwt), cardId);
    }

    private PersonalCardResponse toResponse(PersonalCard card) {
        Money limit = card.getCreditLimit();
        return new PersonalCardResponse(
                card.getId(),
                card.getName(),
                card.getCardType(),
                card.getLastFourDigits(),
                card.getExpirationDate(),
                card.getClosingDay(),
                card.getDueDay(),
                limit == null ? null : limit.amount().toPlainString(),
                card.getStatus(),
                personalCardService.isExpired(card),
                card.getCreatedAt(),
                card.getUpdatedAt());
    }

    private static PersonalCardService.PersonalCardCommand toCommand(UpsertPersonalCardRequest request) {
        Money limit = request.creditLimit() == null ? null : Money.of(request.creditLimit());
        return new PersonalCardService.PersonalCardCommand(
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