package com.finora.card.web;

import com.finora.card.PersonalCardStatus;
import com.finora.card.PersonalCardType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record HouseholdCardResponse(
        UUID id,
        String name,
        PersonalCardType type,
        String lastFourDigits,
        LocalDate expirationDate,
        Integer closingDay,
        Integer dueDay,
        String creditLimit,
        PersonalCardStatus status,
        boolean expired,
        Instant createdAt,
        Instant updatedAt) {}